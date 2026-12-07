package grupp1;
import robocode.*;
import robocode.util.Utils;

import java.awt.*;
import java.awt.geom.Point2D;
import java.awt.geom.Rectangle2D;
import java.util.concurrent.ThreadLocalRandom;
import java.awt.Color;


@SuppressWarnings("SpellCheckingInspection")
public class Decidophobia extends TeamRobot {
    //int designatedZone;
    //double minX;
    //double maxX;
    //int equalCount = 0;
    //int unequalCount = 0;
    //int steps = 0;
    int moveTime = 0;
    Point2D.Double destination = new Point2D.Double();
    Point2D.Double location = new Point2D.Double();
    boolean noTarget = true;
    boolean hasDestination = false;


    @Override
    public void run() {
        setRobotColors();
        while (true) {
            setAdjustGunForRobotTurn(true);
            setAdjustRadarForGunTurn(true);
            //IO.println("Step: " + steps);
            //designateZone();
            noTarget = true;
            if (noTarget) turnRadarRightRadians(getRadarHeadingRadians() + 0.1);
            execute();
        }
        //IO.println("equal count: " + equalCount + "\nUnequal count: " + unequalCount);
    }


    private Point2D.Double chooseDestination() {
        hasDestination = true;
        return new Point2D.Double(ThreadLocalRandom.current().nextDouble(0, getBattleFieldWidth()),
                ThreadLocalRandom.current().nextDouble(0, getBattleFieldHeight()));
    }


    //void designateZone() {
    //    designatedZone = teamCountAlive();
    //    minX = Math.round(getBattleFieldWidth() / teamCountAlive() * (designatedZone - 1));
    //    maxX = getBattleFieldWidth();
    //} ended up not using.


    //int teamCountAlive() {
    //    return 3;
    //}


    private void goTo(Point2D.Double destination) {
        if (((destination.x - 20 < location.x && destination.x + 20 > location.x) && (destination.y - 20 < location.y && destination.y + 20 > location.y)) || moveTime > 100) { hasDestination = false; moveTime = 0; return; }
        Point2D.Double d = new Point2D.Double(destination.x, destination.y);
        location.x = getX();
        location.y = getY();
        d = wallAvoidance(d);
        d.x -= getX();
        d.y -= getY();

        //Atan2 calculates the angle from the positive X axis to the given XY coordinates. Afterwards the total angle has
        //the current body heading subtracted from it. (Imagine the atan2 returns a 50 degree angle from positive X.
        //If we're facing 30 degrees from positive X, we don't want to turn 50 degrees to meet the correct angle, we want
        //to turn the relative amount between the two angles. normalRelativeAngle, takes the calculated atan2 angle,
        //subtracts the body's current angle, and then returns a normalized angle from range -PI to PI, aka the shortest
        //rotation needed to get to the desired angle.
        //I have no idea what's going on with getHeadingRadians(), but it gets the heading in radians.
        double goAngle = Utils.normalRelativeAngle(Math.atan2(d.x, d.y) - getHeadingRadians());
            //IO.println("atan2 of x,y: " + Math.atan2(x, y));
            //IO.println("heading radian: " + getHeadingRadians());
            //IO.println("Unnormalized goAngle: " + (Math.atan2(x, y) - getHeadingRadians()));
            //IO.println("goAngle: " + goAngle);
            //IO.println("Cosine of goAngle: " + Math.cos(goAngle));
        //This sets how much the body needs to turn. I'm not fully sure what arctan(tan(goAngle)) does behind the scenes,
        //but it allows the robot to drive backwards rather than having to correct its body to be facing forward if its
        //more effective to not do so.
        setTurnRightRadians(Math.atan(Math.tan(goAngle)));
                //I used this to figure out what the line above accomplishes:
            //IO.println("goAngle: " + goAngle);
            //IO.println("Arctan tan of goAngle: " + Math.atan(Math.tan(goAngle)));
            //if (Math.atan(Math.tan(goAngle)) == goAngle) {
            //    IO.println("\nEqual count: " + equalCount + "\n\n\n");
            //    ++equalCount;
            //} else {
            //    IO.println("\nUnequal count: " + unequalCount + "\n\n\n");
            //    ++unequalCount;
            //}
            //++steps;
                //I noticed it would always return unequal when facing away from the target angle. If the robot was already
                //facing mostly away, it would correct itself to drive backwards, which got it there quicker and without
                //potentially crashing into walls.

        //The cosine of goAngle is multiplied by the distance to the target location. The less perpendicular it is (aka, the
        //closer the body heading is to the desired angle), the faster it'll go, up to 100%. This allows the robot to be
        //more precise in its movements and not get stuck on walls as often. Hypot I do not understand whatsoever, it just
        //somehow gets the distance between the robot and the target location.
        setAhead(Math.cos(goAngle) * Math.hypot(d.x, d.y));
        moveTime++; //Sometimes the condition for resetting the "hasDestination" bool fails, this is a secondary condition
                    //to make sure the robot doesn't stand still for too long.
    }


    private Point2D.Double wallAvoidance(Point2D.Double d) {
        double bfw = getBattleFieldWidth();
        double bfh = getBattleFieldHeight();
        Rectangle2D.Double battlefield = new Rectangle2D.Double(40, 40, bfw - 40, bfh - 40);
            if (d.x < battlefield.x) {
                d.x = battlefield.x;
            } else if (d.x > battlefield.width) {
                d.x = battlefield.width;
            }
            if (d.y < battlefield.y) {
                d.y = battlefield.y;
            } else if (d.y > battlefield.height) {
                d.y = battlefield.height;
            }
        return d;
    }


    public void onScannedRobot(ScannedRobotEvent event) {
        if (isTeammate(event.getName())) {
            return;
        } //if it's a teammate, we don't want to do any of the following, especially not shoot at them.

        noTarget = false;

        //Get the enemy bearing relative to north (aka, absolute bearing). Our heading has to be added because the
        //getBearingRadians method returns the relative bearing to our heading, so we just reverse that.
        double enemyBearing = event.getBearingRadians() + getHeadingRadians() ;

        //Multiply the enemy's velocity(speed) by the sin(y) of its heading(the direction its facing) minus its
        //bearing(its angle relative to north). This gives us the full
        double enemyVelocity = event.getVelocity() * Math.sin(event.getHeadingRadians() - enemyBearing);
        double firePower = chooseFirePower(event.getDistance());
        double bulletSpeed = 20 - (3 * firePower); //Info from the wiki.

        setTurnRadarRightRadians(Utils.normalRelativeAngle(enemyBearing - getRadarHeadingRadians())); //Follow the enemy
        setTurnGunRightRadians(Utils.normalRelativeAngle(enemyBearing - getGunHeadingRadians()) + enemyVelocity / bulletSpeed);
        setFire(firePower);

        if (!hasDestination) destination = chooseDestination();
        goTo(destination);
    }


    private double chooseFirePower(double eD) {
        if (eD < 100) {
            return Math.min(3.0, getEnergy());
        } else return Math.min(2.0, getEnergy());
    }


    public void onHitRobot(HitRobotEvent event) {
        if (event.getBearing() >= -90 && event.getBearing() <= 90) {
            setBack(40);
        } else {
            setAhead(40);
        }
        hasDestination = false;
    }


    public void onHitWall(HitWallEvent event) {
        if (event.getBearing() >= -90 && event.getBearing() <= 90) {
            setBack(40);
        } else {
            setAhead(40);
        }
        hasDestination = false;
    }


    public void onHitByBullet(HitByBulletEvent event) {
        hasDestination = false;
    }


    public void setRobotColors() {
        setBodyColor(new Color(231, 8, 95));
        setGunColor(new Color(44, 174, 221));
        setRadarColor(new Color(182, 192, 255));
        setScanColor(new Color(105, 135, 255));
    }
}
