package com.antigravity;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import java.awt.geom.Ellipse2D;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class SolarSystemSwingApp extends JFrame {

    private JPanel infoPanel;
    private JLabel nameLabel;
    private JLabel atmosphereLabel;
    private JLabel surfaceLabel;
    private JLabel moonsLabel;
    private JLabel compositionLabel;
    private JLabel moonNamesLabel;
    private JLabel funFactLabel;
    private SolarSystemPanel solarSystemPanel;

    public SolarSystemSwingApp() {
        setTitle("Solar System Infographic");
        setSize(1200, 800);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // Center: Solar System View
        solarSystemPanel = new SolarSystemPanel();
        add(solarSystemPanel, BorderLayout.CENTER);

        // Right: Infographic Pane
        infoPanel = createInfoPanel();
        add(infoPanel, BorderLayout.EAST);

        setLocationRelativeTo(null); // Center on screen

        // Start Animation Loop
        Timer timer = new Timer(16, e -> solarSystemPanel.animate()); // ~60 FPS
        timer.start();
    }

    private JPanel createInfoPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setPreferredSize(new Dimension(350, 800));
        panel.setBackground(new Color(34, 34, 34));
        panel.setBorder(BorderFactory.createMatteBorder(0, 2, 0, 0, new Color(68, 68, 68)));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Zoom & View Controls
        JPanel controls = new JPanel(new FlowLayout(FlowLayout.CENTER));
        controls.setBackground(new Color(34, 34, 34));
        JButton zoomIn = new JButton("+");
        JButton zoomOut = new JButton("-");
        JButton resetView = new JButton("Reset View");

        zoomIn.addActionListener(e -> solarSystemPanel.zoom(1.1));
        zoomOut.addActionListener(e -> solarSystemPanel.zoom(0.9));
        resetView.addActionListener(e -> {
            solarSystemPanel.resetView();
            updateInfo(null); // Clear info
        });

        controls.add(new JLabel("Zoom: ") {
            {
                setForeground(Color.WHITE);
            }
        });
        controls.add(zoomOut);
        controls.add(zoomIn);
        controls.add(resetView);
        controls.setMaximumSize(new Dimension(320, 40));
        panel.add(controls);

        panel.add(Box.createRigidArea(new Dimension(0, 10)));

        JLabel title = new JLabel("Select a Planet");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Arial", Font.BOLD, 24));
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        panel.add(title);

        panel.add(Box.createRigidArea(new Dimension(0, 20)));

        nameLabel = new JLabel(" ");
        nameLabel.setFont(new Font("Arial", Font.BOLD, 30));
        nameLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        panel.add(nameLabel);

        panel.add(Box.createRigidArea(new Dimension(0, 20)));

        atmosphereLabel = createDetailLabel(panel, "Atmosphere:");
        compositionLabel = createDetailLabel(panel, "Composition:");
        surfaceLabel = createDetailLabel(panel, "Surface Type:");
        moonsLabel = createDetailLabel(panel, "Moons:");
        moonNamesLabel = createDetailLabel(panel, "Moon Names:");
        funFactLabel = createDetailLabel(panel, "Fun Fact:");

        return panel;
    }

    private JLabel createDetailLabel(JPanel panel, String titleText) {
        JLabel title = new JLabel(titleText);
        title.setForeground(Color.LIGHT_GRAY);
        title.setFont(new Font("Arial", Font.BOLD, 14));
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        panel.add(title);

        JLabel content = new JLabel(" ");
        content.setForeground(Color.WHITE);
        content.setFont(new Font("Arial", Font.PLAIN, 12));
        content.setAlignmentX(Component.CENTER_ALIGNMENT);
        panel.add(content);

        panel.add(Box.createRigidArea(new Dimension(0, 15)));
        return content;
    }

    private void updateInfo(Planet planet) {
        if (planet == null) {
            nameLabel.setText(" ");
            atmosphereLabel.setText(" ");
            compositionLabel.setText(" ");
            surfaceLabel.setText(" ");
            moonsLabel.setText(" ");
            moonNamesLabel.setText(" ");
            funFactLabel.setText(" ");
            return;
        }

        nameLabel.setText(planet.getName());
        nameLabel.setForeground(planet.getColor());

        atmosphereLabel.setText(
                "<html><div style='width: 250px; text-align: center;'>" + planet.getAtmosphere() + "</div></html>");
        compositionLabel.setText("<html><div style='width: 250px; text-align: center;'>"
                + planet.getCompositionDetails() + "</div></html>");
        surfaceLabel.setText(planet.getSurfaceType());
        moonsLabel.setText(String.valueOf(planet.getNumberOfMoons()));
        moonNamesLabel.setText(
                "<html><div style='width: 250px; text-align: center;'>" + planet.getMoonNames() + "</div></html>");
        funFactLabel.setText("<html><div style='width: 250px; text-align: center; color: #FFFFE0;'>"
                + planet.getFunFact() + "</div></html>");

        infoPanel.revalidate();
        infoPanel.repaint();
    }

    private class SolarSystemPanel extends JPanel {
        private List<Planet> planets;
        private List<Point> stars;
        private List<Point> asteroidBelt;
        private List<Asteroid> strayAsteroids;
        private List<Point> oortCloud;
        private Planet selectedPlanet;
        private double scale = 0.6; // Start zoomed out a bit due to increased spacing

        // Camera offsets
        private double camX = 0;
        private double camY = 0;
        private double targetCamX = 0;
        private double targetCamY = 0;

        // Drag interaction
        private int lastMouseX;
        private int lastMouseY;

        public SolarSystemPanel() {
            setBackground(Color.BLACK);
            planets = SolarSystemData.getPlanets();
            stars = generateStars(300);
            asteroidBelt = generateAsteroidBelt(600);
            strayAsteroids = generateStrayAsteroids(50);
            oortCloud = generateOortCloud(1500);

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    checkClick(e.getX(), e.getY());
                }

                @Override
                public void mousePressed(MouseEvent e) {
                    lastMouseX = e.getX();
                    lastMouseY = e.getY();
                }
            });

            addMouseMotionListener(new MouseMotionAdapter() {
                @Override
                public void mouseDragged(MouseEvent e) {
                    int dx = e.getX() - lastMouseX;
                    int dy = e.getY() - lastMouseY;

                    selectedPlanet = null; // Stop tracking
                    targetCamX += dx / scale;
                    targetCamY += dy / scale;

                    camX += dx / scale;
                    camY += dy / scale;

                    lastMouseX = e.getX();
                    lastMouseY = e.getY();
                    repaint();
                }
            });

            addMouseWheelListener(e -> {
                // Natural zoom: Scroll up (negative) -> Zoom In
                // Scroll down (positive) -> Zoom Out
                double rotation = e.getPreciseWheelRotation();
                // Increased sensitivity from 0.1 to 0.2
                double zoomFactor = 1.0 - (rotation * 0.2);
                zoom(zoomFactor);
            });
        }

        public void zoom(double factor) {
            scale *= factor;
            if (scale < 0.05)
                scale = 0.05;
            if (scale > 10.0)
                scale = 10.0;
            // System.out.println("Zoom Level: " + scale); // Debug
            repaint();
        }

        public void resetView() {
            selectedPlanet = null;
            targetCamX = 0;
            targetCamY = 0;
            scale = 0.6;
            repaint();
        }

        private List<Point> generateStars(int count) {
            List<Point> list = new ArrayList<>();
            Random random = new Random();
            for (int i = 0; i < count; i++) {
                list.add(new Point(random.nextInt(3000) - 1500, random.nextInt(3000) - 1500));
            }
            return list;
        }

        private List<Point> generateAsteroidBelt(int count) {
            List<Point> list = new ArrayList<>();
            Random random = new Random();
            for (int i = 0; i < count; i++) {
                double angle = random.nextDouble() * 2 * Math.PI;
                double dist = 280 + random.nextDouble() * 60;
                list.add(new Point((int) (dist * Math.cos(angle)), (int) (dist * Math.sin(angle))));
            }
            return list;
        }

        private List<Asteroid> generateStrayAsteroids(int count) {
            List<Asteroid> list = new ArrayList<>();
            Random random = new Random();
            for (int i = 0; i < count; i++) {
                list.add(new Asteroid(random.nextInt(2000) - 1000, random.nextInt(2000) - 1000,
                        (random.nextDouble() - 0.5) * 2, (random.nextDouble() - 0.5) * 2));
            }
            return list;
        }

        private List<Point> generateOortCloud(int count) {
            List<Point> list = new ArrayList<>();
            Random random = new Random();
            for (int i = 0; i < count; i++) {
                double angle = random.nextDouble() * 2 * Math.PI;
                double dist = 1200 + random.nextDouble() * 600;
                list.add(new Point((int) (dist * Math.cos(angle)), (int) (dist * Math.sin(angle))));
            }
            return list;
        }

        public void animate() {
            for (Planet planet : planets) {
                double newOrbitAngle = planet.getOrbitAngle() + (planet.getOrbitSpeed() * 0.1);
                planet.setOrbitAngle(newOrbitAngle % 360);

                double newRotationAngle = planet.getRotationAngle() + planet.getRotationSpeed();
                planet.setRotationAngle(newRotationAngle % 360);
            }

            for (Asteroid ast : strayAsteroids) {
                ast.x += ast.vx;
                ast.y += ast.vy;
                if (ast.x > 2000)
                    ast.x = -2000;
                if (ast.x < -2000)
                    ast.x = 2000;
                if (ast.y > 2000)
                    ast.y = -2000;
                if (ast.y < -2000)
                    ast.y = 2000;
            }

            // Camera Tracking Logic
            if (selectedPlanet != null && !selectedPlanet.getName().equals("Sun")) {
                double r = selectedPlanet.getDistance();
                double angle = Math.toRadians(selectedPlanet.getOrbitAngle());
                targetCamX = -(r * Math.cos(angle));
                targetCamY = -(r * Math.sin(angle));
            } else if (selectedPlanet != null && selectedPlanet.getName().equals("Sun")) {
                targetCamX = 0;
                targetCamY = 0;
            }

            if (Math.abs(targetCamX - camX) > 0.1 || Math.abs(targetCamY - camY) > 0.1) {
                camX += (targetCamX - camX) * 0.05;
                camY += (targetCamY - camY) * 0.05;
            }

            repaint();
        }

        private void checkClick(int mouseX, int mouseY) {
            int centerX = getWidth() / 2;
            int centerY = getHeight() / 2;

            // Check Sun Click
            double sunSx = (0 + camX) * scale + centerX;
            double sunSy = (0 + camY) * scale + centerY;
            double sunDist = Math.sqrt(Math.pow(mouseX - sunSx, 2) + Math.pow(mouseY - sunSy, 2));
            double sunHitRadius = Math.max(60 * scale, 30);

            // System.out.println("Click: " + mouseX + "," + mouseY + " SunDist: " + sunDist
            // + " Radius: " + sunHitRadius); // Debug

            if (sunDist <= sunHitRadius) {
                Planet sun = SolarSystemData.SUN;
                if (selectedPlanet == sun) {
                    selectedPlanet = null;
                    updateInfo(null);
                } else {
                    selectedPlanet = sun;
                    updateInfo(sun);
                }
                repaint(); // Ensure repaint
                return;
            }

            for (Planet planet : planets) {
                double r = planet.getDistance();
                double angle = Math.toRadians(planet.getOrbitAngle());

                double wx = r * Math.cos(angle);
                double wy = r * Math.sin(angle);

                double sx = (wx + camX) * scale + centerX;
                double sy = (wy + camY) * scale + centerY;

                double dist = Math.sqrt(Math.pow(mouseX - sx, 2) + Math.pow(mouseY - sy, 2));

                double hitRadius = Math.max((planet.getSize() * scale) + 15, 30);

                if (dist <= hitRadius) {
                    if (selectedPlanet == planet) {
                        selectedPlanet = null;
                        updateInfo(null);
                    } else {
                        selectedPlanet = planet;
                        updateInfo(planet);
                    }
                    repaint(); // Ensure repaint
                    return;
                }
            }

            // Background Click: Deselect if clicking empty space
            if (selectedPlanet != null) {
                selectedPlanet = null;
                updateInfo(null);
                repaint();
            }
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2d = (Graphics2D) g;
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int centerX = getWidth() / 2;
            int centerY = getHeight() / 2;

            // Draw Stars (Background) - Parallax
            g2d.setColor(Color.WHITE);
            for (Point star : stars) {
                if (Math.random() > 0.99)
                    continue;
                double sx = (star.x + camX * 0.1) * scale + centerX;
                double sy = (star.y + camY * 0.1) * scale + centerY;

                if (sx > 0 && sx < getWidth() && sy > 0 && sy < getHeight()) {
                    int size = Math.random() > 0.8 ? 2 : 1;
                    g2d.fillOval((int) sx, (int) sy, size, size);
                }
            }

            // Draw Oort Cloud
            g2d.setColor(new Color(200, 200, 255, 50));
            for (Point p : oortCloud) {
                double ox = (p.x + camX) * scale + centerX;
                double oy = (p.y + camY) * scale + centerY;
                if (ox > 0 && ox < getWidth() && oy > 0 && oy < getHeight()) {
                    g2d.fillOval((int) ox, (int) oy, 1, 1);
                }
            }

            // Draw Sun
            double sunSx = (0 + camX) * scale + centerX;
            double sunSy = (0 + camY) * scale + centerY;
            int sunSize = (int) (60 * scale);
            if (sunSize < 5)
                sunSize = 5;

            // Sun Glow
            float[] dist = { 0.1f, 1.0f };
            Color[] colors = { Color.YELLOW, new Color(255, 140, 0, 0) };
            RadialGradientPaint p = new RadialGradientPaint(
                    new Point((int) sunSx, (int) sunSy),
                    sunSize,
                    dist,
                    colors);
            g2d.setPaint(p);
            g2d.fillOval((int) (sunSx - sunSize), (int) (sunSy - sunSize), sunSize * 2, sunSize * 2);

            // Sun Core
            g2d.setColor(Color.ORANGE);
            g2d.fillOval((int) (sunSx - sunSize / 2), (int) (sunSy - sunSize / 2), sunSize, sunSize);

            // Draw Asteroid Belt
            g2d.setColor(Color.GRAY);
            for (Point pt : asteroidBelt) {
                double ax = (pt.x + camX) * scale + centerX;
                double ay = (pt.y + camY) * scale + centerY;
                int asize = (int) (2 * scale);
                if (asize < 1)
                    asize = 1;
                g2d.fillOval((int) ax, (int) ay, asize, asize);
            }

            // Draw Stray Asteroids
            g2d.setColor(Color.DARK_GRAY);
            for (Asteroid ast : strayAsteroids) {
                double ax = (ast.x + camX) * scale + centerX;
                double ay = (ast.y + camY) * scale + centerY;
                int asize = (int) (3 * scale);
                if (asize < 1)
                    asize = 1;
                g2d.fillOval((int) ax, (int) ay, asize, asize);
            }

            for (Planet planet : planets) {
                // Draw Orbit
                g2d.setColor(new Color(100, 100, 100, 30));
                int r = (int) (planet.getDistance() * scale);
                double orbitCenterX = (0 + camX) * scale + centerX;
                double orbitCenterY = (0 + camY) * scale + centerY;
                g2d.drawOval((int) (orbitCenterX - r), (int) (orbitCenterY - r), r * 2, r * 2);

                // Calculate Position
                double angle = Math.toRadians(planet.getOrbitAngle());
                double wx = planet.getDistance() * Math.cos(angle);
                double wy = planet.getDistance() * Math.sin(angle);

                double sx = (wx + camX) * scale + centerX;
                double sy = (wy + camY) * scale + centerY;

                int size = (int) (planet.getSize() * 2 * scale); // Diameter
                if (size < 4)
                    size = 4; // Min size

                // Draw Selection Ring
                if (planet == selectedPlanet) {
                    g2d.setColor(new Color(0, 255, 0, 150));
                    g2d.setStroke(new BasicStroke(2));
                    g2d.drawOval((int) (sx - size / 2 - 4), (int) (sy - size / 2 - 4), size + 8, size + 8);
                    g2d.setStroke(new BasicStroke(1));
                }

                // Draw Planet with 3D effect
                drawPlanetVisuals(g2d, planet, (int) sx, (int) sy, size);

                // Draw Name
                if (planet == selectedPlanet || scale > 1.5) {
                    g2d.setColor(Color.WHITE);
                    g2d.setFont(new Font("Arial", Font.PLAIN, 10));
                    g2d.drawString(planet.getName(), (int) sx + size / 2 + 5, (int) sy);
                }
            }
        }

        private void drawPlanetVisuals(Graphics2D g2d, Planet planet, int x, int y, int size) {
            Color baseColor = planet.getColor();
            Color darkerColor = baseColor.darker().darker();

            RadialGradientPaint paint = new RadialGradientPaint(
                    new Point(x - size / 6, y - size / 6),
                    size,
                    new float[] { 0.0f, 1.0f },
                    new Color[] { baseColor, darkerColor });
            g2d.setPaint(paint);
            g2d.fillOval(x - size / 2, y - size / 2, size, size);

            if (planet.getName().equals("Saturn") || planet.getName().equals("Uranus")) {
                g2d.setColor(new Color(200, 200, 200, 100));
                g2d.setStroke(new BasicStroke((float) (size * 0.2)));
                g2d.drawOval(x - size, y - size / 4, size * 2, size / 2);
                g2d.setStroke(new BasicStroke(1));
            } else if (planet.getName().equals("Jupiter")) {
                g2d.setColor(new Color(200, 100, 50, 50));
                g2d.fillRect(x - size / 2, y - size / 6, size, size / 6);
                g2d.fillRect(x - size / 2, y + size / 6, size, size / 6);
            } else if (planet.getName().equals("Earth")) {
                g2d.setColor(new Color(34, 139, 34, 150));
                g2d.fillOval(x - size / 4, y - size / 4, size / 2, size / 3);
                g2d.fillOval(x + size / 6, y + size / 6, size / 3, size / 3);
            }
        }
    }

    private static class Asteroid {
        double x, y, vx, vy;

        public Asteroid(double x, double y, double vx, double vy) {
            this.x = x;
            this.y = y;
            this.vx = vx;
            this.vy = vy;
        }
    }
}
