package grupp1;

import robocode.*;

import java.awt.Color;

import robocode.util.Utils;

public class SandraRobot extends TeamRobot {

    // Minns åt vilket håll roboten ska svänga vid nästa träff.
    private boolean turnLeftNext = true;

    // Avståndet roboten försöker hålla till väggarna.
    private final double wallMargin = 120;

    @Override
    public void run() {

        setRobotColors();

        // Gör att kanonen kan svänga oberoende av roboten.
        setAdjustGunForRobotTurn(true);

        while (true) {

            // Kollar om roboten är för nära en vägg.
            if (isNearWall()) {
                avoidWall();
            }

            // Gör att roboten kan köra och söka efter fiender samtidigt.
            setAhead(50);
            setTurnGunLeft(90);

            execute();
        }
    }


    // Om roboten kör in i en vägg.
    @Override
    public void onHitWall(HitWallEvent event) {
        avoidWall();
        ahead(100);
    }

    // När roboten upptäcker en annan robot.
    @Override
    public void onScannedRobot(ScannedRobotEvent event) {

        // Kollar så att det inte är en lagkamrat.
        if (isTeammate(event.getName())) {
            return;
        }

        // Siktar på fienden och attackerar.
        aimAtEnemy(event.getBearing());
        attack(event.getDistance());
    }

    // Om roboten blir träffad av ett skott.
    @Override
    public void onHitByBullet(HitByBulletEvent event) {
        dodgeBullet();
    }

    // Om roboten krockar med en annan robot.
    @Override
    public void onHitRobot(HitRobotEvent event) {
        moveAway(event.getBearing());
    }

    // EGNA METODER

    public void aimAtEnemy(double bearing) {

        double enemyBearing = getHeading() + bearing;
        double gunTurn = enemyBearing - getGunHeading();

        turnGunRight(Utils.normalRelativeAngleDegrees(gunTurn));
    }
    // Anpassar skottstyrkan efter avstånd och egen energi.
    public void attack(double enemyDistance) {

        // Sparar energi genom att skjuta svagare skott.
        if (getEnergy() < 20) {
            fire(1);
        } else if (enemyDistance < 100) {
            fire(3);
        } else if (enemyDistance < 300) {
            fire(2);
        } else {
            fire(1);
        }
    }

    // Kollar om roboten är för nära någon av väggarna.
    public boolean isNearWall() {

        return getX() < wallMargin
                || getY() < wallMargin
                || getX() > getBattleFieldWidth() - wallMargin
                || getY() > getBattleFieldHeight() - wallMargin;
    }

    // Vänder roboten bort från den vägg den är nära.
    public void avoidWall() {

        if (getX() < wallMargin) {
            turnRight(90 - getHeading());
        } else if (getX() > getBattleFieldWidth() - wallMargin) {
            turnRight(270 - getHeading());
        } else if (getY() < wallMargin) {
            turnRight(0 - getHeading());
        } else if (getY() > getBattleFieldHeight() - wallMargin) {
            turnRight(180 - getHeading());
        }
    }

    // Flyttar roboten bort från en kollision.
    public void moveAway(double bearing) {

        // Kollar först så att roboten inte är nära en vägg.
        if (isNearWall()) {
            avoidWall();
            ahead(50);

        } else if (bearing > -90 && bearing <= 90) {
            // Backar om den andra roboten är framför min robot.
            back(50);
        } else {
            ahead(50);
        }
    }

    // Byter riktning när roboten blir träffad.
    public void dodgeBullet() {

        if (turnLeftNext) {
            turnLeft(90);
        } else {
            turnRight(90);
        }

        // Byter värde så att roboten svänger åt andra hållet nästa gång.
        turnLeftNext = !turnLeftNext;

        // Kollar så att roboten inte kör mot en vägg.
        if (isNearWall()) {
            avoidWall();
        }

        ahead(50);
    }

    // Ändrar färgerna på min robot.
    public void setRobotColors() {
        setBodyColor(new Color(180, 150, 220));
        setGunColor(new Color(255, 20, 147));
        setRadarColor(new Color(255, 182, 193));
        setScanColor(new Color(255, 105, 180));
    }
}