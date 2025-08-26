package org.firstinspires.ftc.teamcode;

import com.qualcomm.hardware.sparkfun.SparkFunOTOS;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;

public class Library {
    RobotClass robot;
    double[] wheelSpeeds = new double[2];
    ElapsedTime time = new ElapsedTime(); //defines the time functions to replace the sleep(); function
    Telemetry telemetry;

    boolean isWaiting = false;

    double angularDistance;

    public Library(RobotClass robot, Telemetry telemetry) {
        this.robot = robot;
        this.telemetry = telemetry;
    }

    public double[] getWheelSpeeds() {
        return wheelSpeeds;
    }
    //index 0 == leftSide power
    //index 1 == rightSide power

    public void regularDrive(double forward, double turn) {
        wheelSpeeds[0] = forward - (turn);
        wheelSpeeds[1] = forward + (turn);
    }

    public void tankDrive(double left, double right) {
        wheelSpeeds[0] = left;
        wheelSpeeds[1] = right;
    }

    public void NewNearPerfectDrive(double distanceForward, double power) {
        SparkFunOTOS.Pose2D startPos = robot.myOtos.getPosition();
        double targetX = startPos.x + distanceForward;
        boolean finish = false;
        while (!finish) {
            SparkFunOTOS.Pose2D pos = robot.myOtos.getPosition();
            double distanceToTarget = targetX - pos.x;
            robot.intake.setPower(0.5);
            robot.frontLeft.setPower(power);
            robot.frontRight.setPower(-power);
            robot.backLeft.setPower(power);
            robot.backRight.setPower(-power);

            telemetry.addData("sensorPos", "XYH %.3f %.3f %.3f", pos.x, pos.y, pos.h);
            telemetry.update();
            if (distanceForward > 0) {
                if (distanceToTarget < 0.5) {
                    stopMotors();
                    finish = true;
                }
            } else {
                if (distanceToTarget > 0.5) {
                    stopMotors();
                    robot.intake.setPower(0);
                    finish = true;
                }
            }
        }
    }

    public void moveScrewLift(double power, long time) {
        double startTime = this.time.seconds();
        while (startTime + time > this.time.seconds()) {
            robot.screwLift.setPower(power);
        }
        robot.screwLift.setPower(0);
        //stops the screw lift
    }

    public void stopMotors() {
        //stops the motors
        robot.frontLeft.setPower(0);
        robot.frontRight.setPower(0);
        robot.backLeft.setPower(0);
        robot.backRight.setPower(0);
    }

    public void sleep(double waitTime) {
        double startTime = time.seconds();
        while (startTime + waitTime > time.seconds()) {
            isWaiting = true; // true while the while function is waiting
        }
        isWaiting = false;
    }

    public void screwMeOver(double power, long time) {
        robot.screwLift.setPower(power);
        sleep(time);
        robot.screwLift.setPower(0);
    }

    public void spinLift(double power, long liftPos) {
        robot.liftRight.setPower(-power);
        robot.liftLeft.setPower(-power);
        if (liftPos > robot.liftRight.getCurrentPosition()) {
            while (robot.liftRight.getCurrentPosition() < liftPos) {
                sleep(10);
            } // waits until lift gets to good position
        } else {
            while (robot.liftRight.getCurrentPosition() > liftPos)
                sleep(10);
        }
        robot.liftRight.setPower(0);
        robot.liftLeft.setPower(0);
        // gets lift to rise/ fall based on distance
    }

    public void turnUntilAngle(double angle) {
        boolean finish = false;
        double turnVal = 1;
        double maxErrorAllowed = .15;
        double powerReduce = 1;
        while (!finish) {
            angularDistance = Math.min(Math.abs(robot.getHeading() - angle), Math.abs((180 - Math.abs(robot.getHeading())) + (180 - Math.abs(angle))));
            telemetry.addData("angularDistance", angularDistance);
            telemetry.addData("currentAngle", robot.getHeading());
            telemetry.addData("Power", turnVal);
            telemetry.addData("power reduce", powerReduce);
            telemetry.addData("isDone", finish);
            telemetry.update();
            double currentAngle = robot.getHeading();
            if (currentAngle < 0) {//if negative
                currentAngle += 360;
            }
            if (currentAngle >= angle) {
                if ((currentAngle - angle) <= 180) {
                    //right
                    turnVal = powerReduce;
                } else {
                    //left
                    turnVal = -powerReduce;
                }
            } else {
                if (angle - currentAngle <= 180) {
                    //left
                    turnVal = -powerReduce;
                } else {
                    //right
                    turnVal = powerReduce;
                }
            }
            robot.frontLeft.setPower(turnVal);
            robot.frontRight.setPower(turnVal);
            robot.backLeft.setPower(turnVal);
            robot.backRight.setPower(turnVal);
            if (angularDistance <= 1) {
                powerReduce = .8;
                if (angularDistance <= (maxErrorAllowed)) {
                    telemetry.addData("isDone", finish);
                    telemetry.update();
                    finish = true;
                    stopMotors();
                }
            }
        }
    }

    public void autoRegularDrive(double Forward, double Turn, long time) throws InterruptedException {
        regularDrive(-Forward, Turn);
        robot.frontLeft.setPower(-wheelSpeeds[0]);
        robot.frontRight.setPower(wheelSpeeds[1]);
        robot.backLeft.setPower(-wheelSpeeds[0]);
        robot.backRight.setPower(wheelSpeeds[1]);
        sleep(time);
        regularDrive(0, 0);
        robot.frontLeft.setPower(-wheelSpeeds[0]);
        robot.frontRight.setPower(wheelSpeeds[1]);
        robot.backLeft.setPower(-wheelSpeeds[0]);
        robot.backRight.setPower(wheelSpeeds[1]);
    }

    public void configureOtos() {
        robot.myOtos.setLinearUnit(DistanceUnit.INCH);
        robot.myOtos.setAngularUnit(AngleUnit.DEGREES);
        // set offset if needed
        SparkFunOTOS.Pose2D offset = new SparkFunOTOS.Pose2D(0, 0, 0);
        robot.myOtos.setOffset(offset);
        //adjustments if needed
        robot.myOtos.setLinearScalar(1.0);
        robot.myOtos.setAngularScalar(1.0);
        //calibrate
        robot.myOtos.calibrateImu();
    }

    public void NearPerfectDrive(double distanceForward, double forwardPower) {
        //this is set in inches because we are american
        robot.myOtos.resetTracking();
        SparkFunOTOS.Pose2D pos = robot.myOtos.getPosition();
        distanceForward -= 4.5;
        double startingPos = pos.x;
        double EndPos = startingPos + distanceForward;
        boolean finish = false;
        double maxErrorAllowed = .25;
        double distanceRemaining;
        if (distanceForward < 0) {
            forwardPower = -forwardPower;
            distanceForward = Math.abs(distanceForward);
        }
        while (!finish) {
            robot.frontLeft.setPower(forwardPower);
            robot.frontRight.setPower(-forwardPower);
            robot.backLeft.setPower(forwardPower);
            robot.backRight.setPower(-forwardPower);
            SparkFunOTOS.Pose2D pos2 = robot.myOtos.getPosition();
            distanceRemaining = distanceForward - (Math.abs(pos2.x) - Math.abs(startingPos));
            telemetry.addLine("STARTING");
            telemetry.addData("current", pos2.x);
            telemetry.addData("distance left", distanceRemaining);
            telemetry.update();
            if (distanceRemaining <= 1) {
                forwardPower = .25;
                if (distanceRemaining <= maxErrorAllowed) {
                    stopMotors();
                    finish = true;
                }
            }
        }
    }


}
