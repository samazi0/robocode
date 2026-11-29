package grupp1;
import robocode.*;
import robocode.util.Utils;

public class Sam extends TeamRobot {
    private int timesShotAt = 0; // Keeps track of the amount of times in a row I've been shot at

    @Override
    public void run() {
        while (true) {
            if (isNearWall()) {
                avoidWall();
            } else {
                moveZigZag();
            }
        }
    }

    private void moveZigZag() {
        ahead(100);

        // Scan for enemies
        turnGunRight(360);

        back(100);

        // Scan for enemies again
        turnGunRight(360);
    }

    private boolean isNearWall() {
        double left = getX();
        double right = getBattleFieldWidth() - getX();

        double bottom = getY();
        double top = getBattleFieldHeight() - getY();

        // The closest/smallest distance to a wall
        double closestWallDistance = Math.min(Math.min(left, right), Math.min(top, bottom));

        // Checks if the robot is within a 120px margin of the arenas edge wall
        return closestWallDistance < 120;
    }

    private void avoidWall() {
        // Turn towards the centre of the arena
        turnTowardsCenter();

        // Move foward away from the wall
        ahead(100);
    }

    private void turnTowardsCenter() {
        double centerX = getBattleFieldWidth() / 2;
        double centerY = getBattleFieldHeight() / 2;

        double dx = centerX - getX();
        double dy = centerY - getY();

        // Calculate the angle
        double angle = Math.toDegrees(Math.atan2(dx, dy));

        // Normalize the angle (the shortest turn/rotation needed)
        double normalizedAngle = Utils.normalRelativeAngleDegrees(angle - getHeading());

        // Turn towards the center
        turnRight(normalizedAngle);
    }

    private void aimGunAtEnemy(double robotBearing) {
        // Calculate the absolute bearing to the enemy
        double enemyBearing = getHeading() + robotBearing;

        // Calculate the gun rotation needed
        double gunRotation = Utils.normalRelativeAngleDegrees(enemyBearing - getGunHeading());

        // Turn gun
        turnGunRight(gunRotation);
    }

    private void attack(double enemyDistance) {
        if (enemyDistance < 100) {
            fire(3);
        } else {
            fire(1);
        }
    }

    private void moveAway(double enemyBearing) {
        if (enemyBearing > -90 && enemyBearing <= 90) {
            back(100);
        } else {
            ahead(100);
        }

        // turnRight(45); // Do I need this hmmm?
    }

    @Override
    public void onScannedRobot(ScannedRobotEvent e) {
        // If teammate scanned then don't do anything
        if (isTeammate(e.getName())) {
            return;
        }

        // Aim at enemy and attack
        aimGunAtEnemy(e.getBearing());
        attack(e.getDistance());
    }

    @Override
    public void onHitByBullet(HitByBulletEvent e) {
        timesShotAt++;

        // If more than one bullet hits in a row then change direction
        if (timesShotAt > 1) {
            // Turn away from the bullet's path and move forward
            turnRight(e.getBearing() + 90);
            ahead(100);
            timesShotAt = 0; // Reset
        }
    }

    @Override
    public void onHitRobot(HitRobotEvent e) {
        // If not teammate also attack
        if (!isTeammate(e.getName())) {
            aimGunAtEnemy(e.getBearing());
            attack(0);
        }

        moveAway(e.getBearing());
    }

    @Override
    public void onHitWall(HitWallEvent e) {
        turnTowardsCenter();
        ahead(100);
    }
}
