package org.firstinspires.ftc.teamcode;

import com.qualcomm.hardware.sparkfun.SparkFunOTOS;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.DcMotor;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;

@com.qualcomm.robotcore.eventloop.opmode.Autonomous(name = "specimen_close", group = "auto")
public class specimen_close extends LinearOpMode {
    RobotClass robot;
    Library collection;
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
        collection.configureOtos();
        waitForStart();
        collection.spinLift(0.5, -100);
        collection.NewNearPerfectDrive(9.5, 0.35);
        collection.spinLift(1, -6000); //go up to before the bar
        sleep(500);
        collection.NewNearPerfectDrive(13.25, 0.35);
        collection.spinLift(.75, -7777); //go up to the bar
        collection.NewNearPerfectDrive(-21.75, -0.35);
        collection.spinLift(-1, -100);
        collection.turnUntilAngle(270);
        collection.NewNearPerfectDrive(10, 0.4);
        collection.NewNearPerfectDrive(-10, -0.4);
        collection.turnUntilAngle(0);
        collection.NewNearPerfectDrive(9.5, 0.35);
        collection.spinLift(1, -6000); //go up to before the bar
        sleep(500);
        collection.NewNearPerfectDrive(13, 0.35);
        collection.spinLift(.75, -7777); //go up to the bar
        collection.NewNearPerfectDrive(-21.5, -0.35);
        collection.spinLift(-1, -100);
    }
    public boolean getStopRequested(){
        return isStopRequested();
    }
}