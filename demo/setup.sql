-- Drop the database if it exists to ensure a completely clean setup
DROP DATABASE IF EXISTS calorie_tracker_db;

-- Create the database
CREATE DATABASE calorie_tracker_db;

-- Switch to the newly created database
USE calorie_tracker_db;

-- Create the table to store user profiles
CREATE TABLE profiles (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    room_no VARCHAR(50) NOT NULL,
    age INT,
    gender VARCHAR(10),
    weight DOUBLE,
    height DOUBLE,
    activity_index INT,
    is_profile_set BOOLEAN DEFAULT FALSE,
    UNIQUE KEY unique_user (name, room_no)
);

-- Create the table to store the weekly menu and custom user foods
CREATE TABLE menu_items (
    id INT AUTO_INCREMENT PRIMARY KEY,
    profile_id INT, -- NULL for general menu items, set for user-specific items
    day_of_week ENUM('Sunday', 'Monday', 'Tuesday', 'Wednesday', 'Thursday', 'Friday', 'Saturday'),
    food_name VARCHAR(255) NOT NULL,
    calories DOUBLE NOT NULL,
    protein DOUBLE NOT NULL,
    FOREIGN KEY (profile_id) REFERENCES profiles(id) ON DELETE CASCADE
);

-- Create the table to store individual meal logs
CREATE TABLE meal_logs (
    id INT AUTO_INCREMENT PRIMARY KEY,
    profile_id INT NOT NULL,
    log_date DATE NOT NULL,
    food_name VARCHAR(255) NOT NULL,
    calories DOUBLE NOT NULL,
    protein DOUBLE NOT NULL,
    FOREIGN KEY (profile_id) REFERENCES profiles(id) ON DELETE CASCADE
);

-- Create the table to store exercise logs
CREATE TABLE exercise_logs (
    id INT AUTO_INCREMENT PRIMARY KEY,
    profile_id INT NOT NULL,
    log_date DATE NOT NULL,
    exercise_name VARCHAR(255) NOT NULL,
    duration_minutes INT NOT NULL,
    calories_burned DOUBLE NOT NULL,
    FOREIGN KEY (profile_id) REFERENCES profiles(id) ON DELETE CASCADE
);

-- Create the table to store weight logs over time
CREATE TABLE weight_logs (
    id INT AUTO_INCREMENT PRIMARY KEY,
    profile_id INT NOT NULL,
    log_date DATE NOT NULL,
    weight DOUBLE NOT NULL,
    UNIQUE KEY unique_weight_log (profile_id, log_date),
    FOREIGN KEY (profile_id) REFERENCES profiles(id) ON DELETE CASCADE
);

-- Create a table for default exercises
CREATE TABLE default_exercises (
    id INT AUTO_INCREMENT PRIMARY KEY,
    exercise_name VARCHAR(100) NOT NULL,
    calories_per_minute DOUBLE NOT NULL
);


-- Pre-populate the menu with the provided items
INSERT INTO menu_items (day_of_week, food_name, calories, protein) VALUES
('Sunday', 'Bread/butter/jam', 250, 5),
('Sunday', 'Meals, chicken fry', 700, 35),
('Sunday', 'Parippuvada', 150, 4),
('Sunday', 'Masala Dosa', 300, 8),
('Monday', 'Poori masala', 400, 10),
('Monday', 'Meals', 500, 15),
('Monday', 'Veg Puffs', 200, 5),
('Monday', 'Chicken Biriyani', 600, 30),
('Tuesday', 'Appam, Kuruma', 350, 8),
('Tuesday', 'Meals', 500, 15),
('Tuesday', 'Ullivada', 180, 3),
('Tuesday', 'Puttu, chicken roast', 550, 30),
('Tuesday', 'Chapati, butter chicken', 600, 32),
('Wednesday', 'Idli, sambar, chutney', 300, 10),
('Wednesday', 'Meals, Fish curry/fry', 650, 30),
('Wednesday', 'Sandwich', 250, 12),
('Wednesday', 'Fried rice, chilly chicken', 700, 35),
('Wednesday', 'Fried rice, paneer butter masala', 650, 25),
('Thursday', 'Idiyappam, green peas', 350, 10),
('Thursday', 'Meals', 500, 15),
('Thursday', 'Samosa', 200, 5),
('Thursday', 'Veg Pulav, Chilly gobi', 550, 18),
('Friday', 'Dosa, sambar, chutney', 350, 12),
('Friday', 'Meals, omlet', 600, 25),
('Friday', 'Cutlet', 220, 8),
('Friday', 'Appam, chicken kuruma', 500, 28),
('Friday', 'Appam, veg kuruma', 450, 15),
('Saturday', 'Puttu, Kadala/Cherupayar', 450, 15),
('Saturday', 'Meals', 500, 15),
('Saturday', 'Cream bun', 250, 4),
('Saturday', 'Chana Battura', 500, 18);

-- Pre-populate the default exercises table
INSERT INTO default_exercises (exercise_name, calories_per_minute) VALUES
('Walking (brisk)', 5.5),
('Running (moderate)', 11.0),
('Cycling (moderate)', 8.0),
('Swimming (freestyle)', 9.0),
('Weightlifting (general)', 4.5),
('Yoga', 3.0),
('Jumping Jacks', 10.0);

