package org.firstinspires.ftc.teamcode;

import com.qualcomm.hardware.sparkfun.SparkFunOTOS;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.DcMotor;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.teamcode.Library;
import org.firstinspires.ftc.teamcode.RobotClass;

@com.qualcomm.robotcore.eventloop.opmode.Autonomous(name = "Straight_test", group = "auto")
public class straightTest extends LinearOpMode {

    RobotClass robot;
    specimen_far autoFunc = new specimen_far();
    double angularDistance;
    SparkFunOTOS.Pose2D pos;

    @Override
    public void runOpMode() throws InterruptedException {
        //get hardware mapping
        robot = new RobotClass(hardwareMap);
        //setting motors to brake
        robot.frontLeft.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        robot.frontRight.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        robot.backRight.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        robot.backLeft.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        robot.resetIMU();
        configureOtos();
        waitForStart();
        NewNearPerfectDrive(18.5, 0.35);
        spinLift(1, -6000); //go up to before the bar
        sleep(500);
        NewNearPerfectDrive(0.75, 0.35);
        spinLift(.75, -7777); //go up to the bar
        NewNearPerfectDrive(-29.5, -0.35);
        spinLift(-1, -100);

    }

    public void spinLift(double power, long liftPos) {
        robot.liftRight.setPower(-power);
        robot.liftLeft.setPower(-power);
        if (liftPos > robot.liftLeft.getCurrentPosition()) {
            while (robot.liftLeft.getCurrentPosition() < liftPos && !isStopRequested()) {
                sleep(10);
            } // waits until lift gets to good position
        } else {
            while (robot.liftLeft.getCurrentPosition() > liftPos && !isStopRequested())
                sleep(10);
        }
        robot.liftRight.setPower(0);
        robot.liftLeft.setPower(0);
        // gets lift to rise/ fall based on distance
    }

    public void stopMotors() {
        robot.frontLeft.setPower(0);
        robot.frontRight.setPower(0);
        robot.backLeft.setPower(0);
        robot.backRight.setPower(0);
    }

    public void spinLift( int encoderPos) {
        robot.liftLeft.setTargetPosition(encoderPos);
        robot.liftRight.setTargetPosition(encoderPos);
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
        pos = robot.myOtos.getPosition();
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
    private void NewNearPerfectDrive(double targetDistance, double startingPower) {
        double distanceTheSparkFunSensorMoves = getDistanceTheSparkFunSensorMoves(targetDistance);
        boolean finish = false;
        robot.myOtos.resetTracking();
        pos = robot.myOtos.getPosition();
        while (!finish && !isStopRequested()) {
            robot.frontLeft.setPower(startingPower);
            robot.frontRight.setPower(-startingPower);
            robot.backLeft.setPower(startingPower);
            robot.backRight.setPower(-startingPower);
            pos = robot.myOtos.getPosition();
            double distanceLeft = distanceTheSparkFunSensorMoves - pos.x;
            if (targetDistance == Math.abs(targetDistance)) {
                if (distanceLeft <= .5) {
                    stopMotors();
                    finish = true;
                }
            else {
                if (distanceLeft <= -.5) {
                    stopMotors();
                    finish = true;
                }
            }
            }
        }

    }

    private static double getDistanceTheSparkFunSensorMoves(double targetDistance) {
        double robotLength = 18; //in inches this the robot length
        double distanceFromFrontOfRobotToSparkFunSensor = (robotLength/2); //in inches this defines the distance from the front of the robot to the sensor
        double distanceFromBackOfRobotToSparkFunSensor = (robotLength/2); //in inches this defines the distance from the back of the robot to the sensor
        double distanceTheSparkFunSensorMoves = targetDistance - distanceFromBackOfRobotToSparkFunSensor - distanceFromFrontOfRobotToSparkFunSensor;
        return distanceTheSparkFunSensorMoves;
    }

    private void nonGavinOdos(double distanceForward, double power) throws InterruptedException {
        robot.myOtos.resetTracking();
        SparkFunOTOS.Pose2D pos = robot.myOtos.getPosition();
        distanceForward -= 4.5;
        double startPos = pos.x;
        boolean finish = false;
        double endPos = startPos + distanceForward;
        while (!finish && !isStopRequested()) {
            robot.intake.setPower(0.75);
            robot.frontLeft.setPower(power);
            robot.frontRight.setPower(-power);
            robot.backLeft.setPower(power);
            robot.backRight.setPower(-power);
            SparkFunOTOS.Pose2D pos2 = robot.myOtos.getPosition();
            if (distanceForward > 0) {
                if (pos2.x >= endPos) {
                    stopMotors();
                    robot.intake.setPower(0);
                    finish = true;
                }
            } else {
                if (pos2.x <= endPos) {
                    stopMotors();
                    robot.intake.setPower(0);
                    finish = true;
                }
            }
            telemetry.addData("Distance remaining", endPos - pos.x);
        }
    }
}