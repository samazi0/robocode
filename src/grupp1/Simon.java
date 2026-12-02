package grupp1;
import robocode.*;
import robocode.util.Utils;

import java.awt.geom.Point2D;
import java.awt.geom.Rectangle2D;


public class Simon extends TeamRobot {
    //int designatedZone;
    //double minX;
    //double maxX;
    //int equalCount = 0;
    //int unequalCount = 0;
    int steps = 0;
    boolean debugMode = false;
    Point2D.Double destination = new Point2D.Double();


    @Override
    public void run() {
        while (steps < 1000) {
            setAdjustGunForRobotTurn(true);
            setAdjustRadarForGunTurn(true);
            //IO.println("Step: " + steps);
            //designateZone();
            destination.x = 800;
            destination.y = 600;
            goTo(destination);
            execute();
            steps++;
        }
        //IO.println("equal count: " + equalCount + "\nUnequal count: " + unequalCount);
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
        Point2D.Double d = new Point2D.Double(destination.x, destination.y);
        Point2D.Double l = new Point2D.Double(getX(), getY());
        d = wallAvoidance(d, l);
        d.x -= getX();
        d.y -= getY();

        //Atan2 calculates the angle from the positive X axis to the given XY coordinates. Afterwards the total angle has
        //the current body heading subtracted from it. (Imagine the atan2 returns a 50 degree angle from positive X.
        //If we're facing 30 degrees from positive X, we don't want to turn 50 degrees to meet the correct angle, we want
        //to turn the relative amount between the two angles. normalRelativeAngle, as far as I understand it, takes the
        //calculated atan2 angle, subtracts the body's current angle, and then returns a normalized angle from range -PI
        //to PI... or some such. I have no idea what's going on with getHeadingRadians(). I cannot find the source of
        //how it gets the current heading, it just does. Don't ask me how.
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
        //closer the body heading is to the desired angle), the fast it'll go, up to 100%. This allows the robot to be
        //more precise in its movements and not get stuck on walls as often. Hypot I do not understand whatsoever, it just
        //somehow gets the distance between the robot and the target location.
        setAhead(Math.cos(goAngle) * Math.hypot(d.x, d.y));

    }



    private Point2D.Double wallAvoidance(Point2D.Double d, Point2D.Double l) {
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
        double distance = event.getDistance();
        double velocity = event.getVelocity();
        IO.println("Tank spotting " + distance + " units away going at " + velocity + " whatever the fuck units this program uses per something.");

        if (isTeammate(event.getName())) {
            return;
        }

        fire(1);
    }


    public void onHitByBullet(HitByBulletEvent event) {
        turnGunRight(event.getBearing());
        fire(2);
    }
}
