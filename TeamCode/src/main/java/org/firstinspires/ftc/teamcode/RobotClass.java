package org.firstinspires.ftc.teamcode;

import com.qualcomm.hardware.bosch.BNO055IMU;
import com.qualcomm.hardware.rev.RevHubOrientationOnRobot;
import com.qualcomm.hardware.sparkfun.SparkFunOTOS;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.IMU;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.AxesOrder;
import org.firstinspires.ftc.robotcore.external.navigation.AxesReference;
import org.firstinspires.ftc.robotcore.external.navigation.Orientation;

public class RobotClass {
    DcMotor frontLeft, frontRight, backLeft, backRight, liftLeft, liftRight, screwLift, backArm;
    IMU imu;
    SparkFunOTOS myOtos;
    CRServo intake;
    CRServo armIntake;

    public RobotClass(HardwareMap hardwareMap) {
        //assign hardware mapping
        frontLeft = hardwareMap.get(DcMotor.class, "frontLeft");
        frontRight = hardwareMap.get(DcMotor.class, "frontRight");
        backLeft = hardwareMap.get(DcMotor.class, "backLeft");
        backRight = hardwareMap.get(DcMotor.class, "backRight");
        liftLeft = hardwareMap.get(DcMotor.class, "liftLeft");
        liftRight = hardwareMap.get(DcMotor.class, "liftRight");
        screwLift = hardwareMap.get(DcMotor.class, "screwLift");
        backArm = hardwareMap.get(DcMotor.class, "backArm");
        armIntake = hardwareMap.get(CRServo.class, "armIntake");
        intake = hardwareMap.get(CRServo.class, "intake");
        //motor config
        //set the lift to reverse because the lift goes backwards
        liftLeft.setDirection(DcMotor.Direction.REVERSE);
        liftRight.setDirection(DcMotor.Direction.REVERSE);
        //configures encoder because the liftRight encoder does not work correctly.
        liftRight.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        liftLeft.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        backArm.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);

       //imu things
        imu = hardwareMap.get(IMU.class, "imu");
        RevHubOrientationOnRobot orientationOnRobot = new RevHubOrientationOnRobot(
                RevHubOrientationOnRobot.LogoFacingDirection.RIGHT,
                RevHubOrientationOnRobot.UsbFacingDirection.UP
        );
        imu.initialize(new IMU.Parameters(orientationOnRobot));
        //sparkfun sensor stuff
        myOtos = hardwareMap.get(SparkFunOTOS.class, "sparkFun");
    }
    // get's the direction that the robot is facing using the built in IMU
    public double getHeading() {
        Orientation theta = imu.getRobotOrientation(AxesReference.INTRINSIC, AxesOrder.XYZ, AngleUnit.DEGREES);
        return theta.thirdAngle;
    }
    public void resetIMU(){
        imu.resetYaw();
    }
}
