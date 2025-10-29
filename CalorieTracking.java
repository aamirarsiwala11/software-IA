import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Scanner;

class InvalidInputException extends Exception {
    public InvalidInputException(String message) {
        super(message);
    }
}


abstract class Person {
    protected double weight;
    protected double height;
    protected int age;

    public Person(double weight, double height, int age) {
        this.weight = weight;
        this.height = height;
        this.age = age;
    }

    public abstract double calculateBMI();

    public abstract double calculateBodyFat(String gender);
}

class Male extends Person {
    public Male(double weight, double height, int age) {
        super(weight, height, age);
    }

    @Override
    public double calculateBMI() {
        return weight / Math.pow(height, 2);
    }

    @Override
    public double calculateBodyFat(String gender) {
        double bmi = calculateBMI();
        return (1.20 * bmi) + (0.23 * age) - 16.2;
    }
}


class Female extends Person {
    public Female(double weight, double height, int age) {
        super(weight, height, age);
    }

    @Override
    public double calculateBMI() {
        return weight / Math.pow(height, 2);
    }

    @Override
    public double calculateBodyFat(String gender) {
        double bmi = calculateBMI();
        return (1.20 * bmi) + (0.23 * age) - 5.4;
    }
}

public class CalorieTracking {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        double weight = 0, height = 0;
        int age = 0, activityLevel = 0;
        String gender = "";

        
        while (true) {
            try {
                weight = getValidWeight(scanner);
                break;
            } catch (InvalidInputException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }

        
        while (true) {
            try {
                height = getValidHeight(scanner);
                break;
            } catch (InvalidInputException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }

      
        while (true) {
            try {
                age = getValidAge(scanner);
                break;
            } catch (InvalidInputException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }

        
        while (true) {
            try {
                gender = getValidGender(scanner);
                break;
            } catch (InvalidInputException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }

        
        while (true) {
            try {
                activityLevel = getValidActivityLevel(scanner);
                break;
            } catch (InvalidInputException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }

        
        Person person;
        if (gender.equalsIgnoreCase("m")) {
            person = new Male(weight, height, age);
        } else {
            person = new Female(weight, height, age);
        }

     
        double bmi = person.calculateBMI();
        double bodyFat = person.calculateBodyFat(gender);
        System.out.println("Your BMI is: " + bmi);
        System.out.println("Your estimated body fat percentage is: " + bodyFat + "%");

        writeProgressToFile(weight, height, bmi, bodyFat);

        
        double bmr = calculateBMR(weight, height, age, gender);
        double tdee = calculateTDEE(bmr, activityLevel);
        System.out.println("Your Total Daily Energy Expenditure (TDEE)/Maintenance Calories is: " + tdee + " calories/day");

      
        System.out.print("Do you want to 'cut', 'gain', or 'maintain' your weight? \n");
        String goal = scanner.next();

        
        double suggestedCalories = suggestCalories(goal, tdee);
        System.out.println("Based on your goal, you should consume around " + suggestedCalories + " calories/day.");

       
        switch (goal.toLowerCase()) {
            case "cut":
                displayDietPlan("CUTTING DIET PLANS.txt");
                break;
            case "gain":
                displayDietPlan("BULKING DIET PLANS.txt");
                break;
            case "maintain":
                displayDietPlan("MAINTENANCE DIET PLANS.txt");
                break;
            default:
                System.out.println("Invalid goal entered. Displaying maintenance diet plan.");
                displayDietPlan("MAINTENANCE DIET PLANS.txt");
                break;
        }

        
        System.out.print("\nWould you like to see your progress so far? (yes/no): ");
        String showProgress = scanner.next();
        if (showProgress.equalsIgnoreCase("yes")) {
            displayProgress();
        }

        scanner.close();
    }

    
    private static double getValidWeight(Scanner scanner) throws InvalidInputException {
        System.out.print("Enter your weight (in kg): ");
        double weight = scanner.nextDouble();
        if (weight <= 0 || weight > 500) {
            throw new InvalidInputException("Please enter a valid weight in kilograms (1-500 kg)!");
        }
        return weight;
    }

    
    private static double getValidHeight(Scanner scanner) throws InvalidInputException {
        System.out.print("Enter your height (in meters): ");
        double height = scanner.nextDouble();
        if (height <= 0 || height > 3) {
            throw new InvalidInputException("Please enter a valid height in meters (0.01-3 m)!");
        }
        return height;
    }

    
    private static int getValidAge(Scanner scanner) throws InvalidInputException {
        System.out.print("Enter your age: ");
        int age = scanner.nextInt();
        if (age <= 0 || age > 120) {
            throw new InvalidInputException("Please enter a valid age (1-120)!");
        }
        return age;
    }

    
    private static String getValidGender(Scanner scanner) throws InvalidInputException {
        System.out.print("Enter your gender (m/f): ");
        String gender = scanner.next();
        if (!gender.equalsIgnoreCase("m") && !gender.equalsIgnoreCase("f")) {
            throw new InvalidInputException("Please enter a valid gender (m/f)!");
        }
        return gender;
    }

  
    private static int getValidActivityLevel(Scanner scanner) throws InvalidInputException {
        System.out.print("Enter your activity level (1- Sedentary, 2- Lightly active, 3- Moderately active, 4- Very active, 5- Super active): ");
        int activityLevel = scanner.nextInt();
        if (activityLevel < 1 || activityLevel > 5) {
            throw new InvalidInputException("Please enter a valid activity level (1-5)!");
        }
        return activityLevel;
    }

    
    public static double calculateBMR(double weight, double height, int age, String gender) {
        if (gender.equalsIgnoreCase("m")) {
            return 10 * weight + 6.25 * (height * 100) - 5 * age + 5; // Mifflin-St Jeor formula
        } else {
            return 10 * weight + 6.25 * (height * 100) - 5 * age - 161; 
        }
    }

    
    public static double calculateTDEE(double bmr, int activityLevel) {
        double activityFactor;
        switch (activityLevel) {
            case 1: activityFactor = 1.2; break;
            case 2: activityFactor = 1.375; break;
            case 3: activityFactor = 1.55; break;
            case 4: activityFactor = 1.725; break;
            case 5: activityFactor = 1.9; break;
            default: activityFactor = 1.2; break;
        }
        return bmr * activityFactor;
    }

   
    public static void writeProgressToFile(double weight, double height, double bmi, double bodyFat) {
        try (PrintWriter writer = new PrintWriter(new FileWriter("progress.txt", true))) {
            String timestamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());
            writer.printf("%s - Weight: %.2f kg, Height: %.2f m, BMI: %.2f, Body Fat: %.2f%%\n",
                    timestamp, weight, height, bmi, bodyFat);
        } catch (IOException e) {
            System.out.println("An error occurred while saving progress: " + e.getMessage());
        }
    }

    
    public static double suggestCalories(String goal, double tdee) {
        switch (goal.toLowerCase()) {
            case "cut": return tdee - 500; 
            case "gain": return tdee + 500; 
            default: return tdee; 
        }
    }

    
    public static void displayDietPlan(String fileName) {
        try (Scanner fileScanner = new Scanner(new File(fileName))) {
            System.out.println("Diet Plan:");
            while (fileScanner.hasNextLine()) {
                System.out.println(fileScanner.nextLine());
            }
        } catch (FileNotFoundException e) {
            System.out.println("Diet plan file not found.");
        }
    }

    
    public static void displayProgress() {
        try (Scanner fileScanner = new Scanner(new File("progress.txt"))) {
            System.out.println("Your Progress:");
            while (fileScanner.hasNextLine()) {
                System.out.println(fileScanner.nextLine());
            }
        } catch (FileNotFoundException e) {
            System.out.println("No progress file found.");
        }
    }
}
