package org.firstinspires.ftc.teamcode;

import android.annotation.SuppressLint;

import com.qualcomm.hardware.sparkfun.SparkFunOTOS;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorSimple;

// adds to list of teleop programs
@TeleOp(name = "SixWheel", group = "driving")
// this is just for six wheel
public class SixWheel extends LinearOpMode {

    RobotClass robot;
    Library collection;
    double angle;
    boolean idk = false;

    // makes it so i can access the the motors from different children classes
    @SuppressLint("DefaultLocale")
    @Override
    public void runOpMode() {
        //gets hardware mapping from RobotClass.java
        robot = new RobotClass(hardwareMap);
        collection = new Library(robot, telemetry);
        //waits for start
        robot.myOtos.resetTracking();
        robot.myOtos.calibrateImu();
        waitForStart();

        robot.liftRight.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        robot.liftLeft.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        while (opModeIsActive()) {
//            //sets variables for drivetrain (straight: gamepad1.left_stick_y, turn: gamepad1.right_stick_x)
//            //collection.tankDrive(gamepad1.left_stick_y, gamepad1.right_stick_y);
            collection.regularDrive(gamepad1.left_stick_y, gamepad1.right_stick_x);
            double[] wheelSpeeds = collection.getWheelSpeeds();
            robot.frontLeft.setPower(-wheelSpeeds[0]);
            robot.frontRight.setPower(wheelSpeeds[1]);
            robot.backLeft.setPower(-wheelSpeeds[0]);
            robot.backRight.setPower(wheelSpeeds[1]);
            //arm control (gamepad1.right_trigger: up, gamepad1.right_bumper: down)
            if (gamepad1.right_trigger > .15) {
                robot.backArm.setPower(gamepad1.right_trigger * .35);
            } else if (gamepad1.right_bumper) {
                robot.backArm.setPower(-0.35);
            } else {
                robot.backArm.setPower(0);
            }
            //claw control (gamepad1.left_trigger: open, gamepad1.left_bumper: close)
            robot.armIntake.setPower((gamepad2.right_trigger * .40) - (gamepad2.left_trigger * .40));
            //intake setting (gamepad2.right_trigger: intake, gamepad2.left_trigger: extake)
            robot.intake.setPower((gamepad2.right_trigger * .40) - (gamepad2.left_trigger * .40));
            //lift setting (gamepad2.right_stick_y)
            robot.liftLeft.setPower(gamepad2.right_stick_y);
            robot.liftRight.setPower(gamepad2.right_stick_y);
            //screw lift setting and encoder safeguards (gamepad2.left_stick_y)
            if (robot.screwLift.getCurrentPosition() > -10480 && (gamepad2.left_stick_y < 0)) {
                robot.screwLift.setPower(gamepad2.left_stick_y);
            } else if (robot.screwLift.getCurrentPosition() < 2550 && (gamepad2.left_stick_y > 0)) {
                robot.screwLift.setPower(gamepad2.left_stick_y);
            } else {
                robot.screwLift.setPower(0);
            }
                //telemetry
                SparkFunOTOS.Pose2D pos = robot.myOtos.getPosition();
                telemetry.addLine(String.format("heading: %4.3f", robot.getHeading()));
                telemetry.addData("LiftPosRight", robot.liftRight.getCurrentPosition());
                telemetry.addData("LiftPosLeft", robot.liftLeft.getCurrentPosition());
                telemetry.addData("ScrewPos", robot.screwLift.getCurrentPosition());
                telemetry.addData("Pos", "XYH %.2f %.2f %.2f", pos.x, pos.y, pos.h);
                telemetry.addData("arm", robot.backArm.getPower());
//                telemetry.addData("claw", robot.armIntake.getPosition());
                telemetry.addData("humor Detection", "no humor detected because doig is not funny but i am :)");
                telemetry.update();
            }
        }
    }