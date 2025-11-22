package com.antigravity;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;

public class SolarSystemData {
        public static List<Planet> getPlanets() {
                List<Planet> planets = new ArrayList<>();

                // Data is approximate for visualization and infographic purposes
                // Speeds are relative: Mercury fast, Neptune slow
                // Distances increased for better separation
                planets.add(new Planet("Mercury", 10, 80, Color.GRAY, "Oxygen, Sodium, Hydrogen, Helium, Potassium",
                                "Rocky", 0, 4.0, 1.0,
                                "Oxygen: 42%, Sodium: 29%, Hydrogen: 22%, Helium: 6%, Potassium: 0.5%", "None",
                                "Mercury is the smallest planet in our solar system."));

                planets.add(new Planet("Venus", 18, 130, Color.ORANGE, "Carbon Dioxide, Nitrogen", "Rocky", 0, 3.0,
                                -0.5,
                                "Carbon Dioxide: 96.5%, Nitrogen: 3.5%", "None",
                                "Venus spins in the opposite direction to most planets."));

                planets.add(new Planet("Earth", 20, 190, Color.BLUE, "Nitrogen, Oxygen", "Rocky, Water", 1, 2.5, 2.0,
                                "Nitrogen: 78%, Oxygen: 21%, Argon: 0.9%, Other: 0.1%", "The Moon",
                                "Earth is the only planet known to support life."));

                planets.add(new Planet("Mars", 15, 250, Color.RED, "Carbon Dioxide, Nitrogen, Argon", "Rocky", 2, 2.0,
                                1.9,
                                "Carbon Dioxide: 95%, Nitrogen: 2.8%, Argon: 2%", "Phobos, Deimos",
                                "Mars is home to Olympus Mons, the tallest volcano in the solar system."));

                planets.add(new Planet("Jupiter", 50, 380, new Color(245, 222, 179), "Hydrogen, Helium", "Gas Giant",
                                79, 1.0, 4.0,
                                "Hydrogen: 90%, Helium: 10%", "Io, Europa, Ganymede, Callisto...",
                                "Jupiter is so big that all the other planets could fit inside it."));

                planets.add(new Planet("Saturn", 45, 520, new Color(255, 215, 0), "Hydrogen, Helium", "Gas Giant", 82,
                                0.8, 3.8,
                                "Hydrogen: 96%, Helium: 3%", "Titan, Enceladus, Mimas, Rhea...",
                                "Saturn's rings are made mostly of ice particles."));

                planets.add(new Planet("Uranus", 35, 650, new Color(173, 216, 230), "Hydrogen, Helium, Methane",
                                "Ice Giant", 27, 0.6, -3.0,
                                "Hydrogen: 83%, Helium: 15%, Methane: 2%", "Titania, Oberon, Umbriel, Ariel...",
                                "Uranus rotates on its side."));

                planets.add(new Planet("Neptune", 34, 780, new Color(0, 0, 139), "Hydrogen, Helium, Methane",
                                "Ice Giant", 14, 0.5, 3.2,
                                "Hydrogen: 80%, Helium: 19%, Methane: 1.5%", "Triton, Proteus, Nereid...",
                                "Neptune has the strongest winds in the solar system."));

                return planets;
        }

        public static final Planet SUN = new Planet("Sun", 60, 0, Color.YELLOW, "Hydrogen, Helium", "Star", 0, 0, 0,
                        "Hydrogen: 73%, Helium: 25%", "None",
                        "The Sun accounts for 99.86% of the mass in the solar system.");

        public static Planet getSun() {
                return SUN;
        }
}
