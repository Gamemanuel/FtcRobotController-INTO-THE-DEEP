package org.firstinspires.ftc.teamcode;

import com.qualcomm.hardware.sparkfun.SparkFunOTOS;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.DcMotor;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;

@com.qualcomm.robotcore.eventloop.opmode.Autonomous(name = "odosTest", group = "auto")
public class odosTest extends LinearOpMode {
    Library collection;
    RobotClass robot;
    double angularDistance;
    specimen_far autoFunc = new specimen_far();

    @Override
    public void runOpMode() throws InterruptedException {
        //get hardware mapping
        robot = new RobotClass(hardwareMap);
        collection = new Library(robot, telemetry);
        //setting motors to brake
        robot.frontLeft.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        robot.frontRight.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        robot.backRight.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        robot.backLeft.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);

        robot.resetIMU();
        configureOtos();
        waitForStart();
        nonGavinOdos(19.5, 0.5);
        sleep(1000);
        nonGavinOdos(19.5, 0.5);
    }
    private void nonGavinOdos(double distanceForward, double power) {
        SparkFunOTOS.Pose2D startPos = robot.myOtos.getPosition();
        double targetX = startPos.x + distanceForward;
        boolean finish = false;
        while (!finish && !isStopRequested()) {
            SparkFunOTOS.Pose2D pos = robot.myOtos.getPosition();
            double distanceToTarget = targetX - pos.x;

            robot.frontLeft.setPower(power);
            robot.frontRight.setPower(-power);
            robot.backLeft.setPower(power);
            robot.backRight.setPower(-power);

            telemetry.addData("sensorPos", "XYH %.3f %.3f %.3f", pos.x, pos.y, pos.h);
            telemetry.update();
            if (distanceToTarget < 0.5) {
                stopMotors();
                finish = true;
            }
        }
    }
    public void screwMeOver (double power, long time) {
        robot.screwLift.setPower(power);
        sleep(time);
        robot.screwLift.setPower(0);
    }
    public void stopMotors() {
        robot.frontLeft.setPower(0);
        robot.frontRight.setPower(0);
        robot.backLeft.setPower(0);
        robot.backRight.setPower(0);
    }
//    public void spinLiftE( int encoderPos) {
//        robot.liftRight.setTargetPosition(encoderPos);
//        robot.liftRight.setMode(DcMotor.RunMode.RUN_TO_POSITION);
//        robot.liftRight.setPower(0.5);
//        robot.liftLeft.setPower(0.5);
//        while ((robot.liftRight.getCurrentPosition() != encoderPos) && isStopRequested()) {
//            robot.liftLeft.setPower(robot.liftRight.getPower());
//            telemetry.addData("LiftPos", robot.liftLeft.getCurrentPosition());
//            telemetry.update();
//        }
//    }
    public void spinLiftT (double power, long time) {
        robot.liftRight.setPower(-power);
        robot.liftLeft.setPower(-power);
        sleep(time);
        robot.liftRight.setPower(0);
        robot.liftLeft.setPower(0);
    }

    public void spinLift(double power, long liftPos) {
        robot.liftRight.setPower(-power);
        robot.liftLeft.setPower (-power);
        if (liftPos > robot.liftRight.getCurrentPosition())  {
            while (robot.liftRight.getCurrentPosition() < liftPos  && !isStopRequested()) {
                sleep(10);
            } // waits until lift gets to good position
        } else {
            while (robot.liftRight.getCurrentPosition() > liftPos && !isStopRequested())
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
        while (!finish && !isStopRequested()) {
            opModeIsActive();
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
        collection.regularDrive(-Forward, Turn);
        double[] wheelSpeeds = collection.getWheelSpeeds();
        robot.frontLeft.setPower(-wheelSpeeds[0]);
        robot.frontRight.setPower(wheelSpeeds[1]);
        robot.backLeft.setPower(-wheelSpeeds[0]);
        robot.backRight.setPower(wheelSpeeds[1]);
        sleep(time);
        collection.regularDrive(0, 0);
        robot.frontLeft.setPower(-wheelSpeeds[0]);
        robot.frontRight.setPower(wheelSpeeds[1]);
        robot.backLeft.setPower(-wheelSpeeds[0]);
        robot.backRight.setPower(wheelSpeeds[1]);
    }

    private void configureOtos() {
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

    private void NearPerfectDrive(double distanceForward, double forwardPower) {
        //this is set in inches because we are american
        robot.myOtos.resetTracking();
        SparkFunOTOS.Pose2D pos = robot.myOtos.getPosition();
        distanceForward -= 4.5; ///HERE
        double startingPos = pos.x;
        //double EndPos = startingPos + distanceForward;
        boolean finish = false;
        double maxErrorAllowed = .25;
        double distanceRemaining;
        if (distanceForward < 0) {
            forwardPower = -forwardPower;
            distanceForward = Math.abs(distanceForward);
        }
        while (!finish && !isStopRequested()) {
            robot.frontLeft.setPower(forwardPower);
            robot.frontRight.setPower(-forwardPower);
            robot.backLeft.setPower(forwardPower);
            robot.backRight.setPower(-forwardPower);
            SparkFunOTOS.Pose2D pos2 = robot.myOtos.getPosition();
            distanceRemaining = distanceForward - (Math.abs(pos2.x) - Math.abs(startingPos));
            telemetry.addLine("STARTING");
            telemetry.addData("currentPosX", pos2.x);
            telemetry.addData("distance left", distanceRemaining);
            telemetry.addData("Pos", "XYH %.2f %.2f %.2f", pos2.x, pos2.y, pos2.h);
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