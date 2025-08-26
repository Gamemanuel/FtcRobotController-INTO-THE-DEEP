package org.firstinspires.ftc.teamcode;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.DcMotor;
@com.qualcomm.robotcore.eventloop.opmode.Autonomous(name = "specimen_far", group = "auto")
public class specimen_far extends LinearOpMode {
    RobotClass robot;
    Library collection;
    specimen_far autoFunc = new specimen_far();
    double angularDistance;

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
        collection.NearPerfectDrive(8,.40);// way too far
        collection.spinLift(1, 5000); //go up to before the bar
        collection.NearPerfectDrive(3.5,.35); // going back for some reason?
        collection.spinLift(.75, 7300); //go up to the bar
        collection.screwMeOver(1, 1000);
        collection.NearPerfectDrive(-3.5,.40);
        collection.spinLift(-1, 0);
        collection.screwMeOver(-1, 900);
        collection.NearPerfectDrive(-10,.40);
        collection.turnUntilAngle(270);
        collection.NearPerfectDrive(10,.40);
    }

}