package com.antigravity;

import java.awt.Color;

public class Planet {
    private String name;
    private double size; // Relative size for visualization
    private double distance; // Relative distance for visualization
    private Color color;
    private String atmosphere;
    private String surfaceType;
    private int numberOfMoons;

    // Animation properties
    private double orbitAngle;
    private double orbitSpeed;
    private double rotationAngle;
    private double rotationSpeed;

    // Detailed Info
    private String compositionDetails;
    private String moonNames;
    private String funFact;

    public Planet(String name, double size, double distance, Color color, String atmosphere, String surfaceType,
            int numberOfMoons, double orbitSpeed, double rotationSpeed, String compositionDetails, String moonNames,
            String funFact) {
        this.name = name;
        this.size = size;
        this.distance = distance;
        this.color = color;
        this.atmosphere = atmosphere;
        this.surfaceType = surfaceType;
        this.numberOfMoons = numberOfMoons;
        this.orbitSpeed = orbitSpeed;
        this.rotationSpeed = rotationSpeed;
        this.orbitAngle = Math.random() * 360; // Random start angle
        this.rotationAngle = 0;
        this.compositionDetails = compositionDetails;
        this.moonNames = moonNames;
        this.funFact = funFact;
    }

    public String getName() {
        return name;
    }

    public double getSize() {
        return size;
    }

    public double getDistance() {
        return distance;
    }

    public Color getColor() {
        return color;
    }

    public String getAtmosphere() {
        return atmosphere;
    }

    public String getSurfaceType() {
        return surfaceType;
    }

    public int getNumberOfMoons() {
        return numberOfMoons;
    }

    public double getOrbitAngle() {
        return orbitAngle;
    }

    public void setOrbitAngle(double orbitAngle) {
        this.orbitAngle = orbitAngle;
    }

    public double getOrbitSpeed() {
        return orbitSpeed;
    }

    public double getRotationAngle() {
        return rotationAngle;
    }

    public void setRotationAngle(double rotationAngle) {
        this.rotationAngle = rotationAngle;
    }

    public double getRotationSpeed() {
        return rotationSpeed;
    }

    public String getCompositionDetails() {
        return compositionDetails;
    }

    public String getMoonNames() {
        return moonNames;
    }

    public String getFunFact() {
        return funFact;
    }
}
