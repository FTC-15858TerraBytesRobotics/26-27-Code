package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;

public class intake26 {

    //Intake motors
    private DcMotor intakeMotor;
    public DcMotorEx carouselMotor;
    public void init(HardwareMap hardwareMap) {
        // Hardware mapping
        intakeMotor  = hardwareMap.get(DcMotor.class, "intake");
        carouselMotor = hardwareMap.get(DcMotorEx.class, "carousel");

        // Motor directions
        intakeMotor.setDirection(DcMotor.Direction.FORWARD);
        carouselMotor.setDirection(DcMotor.Direction.FORWARD);

        carouselMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        carouselMotor.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);

        carouselMotor.setTargetPositionTolerance(ArmedPositC);
        carouselMotor.setTargetPosition(0);
        carouselMotor.setMode((DcMotor.RunMode.RUN_TO_POSITION));
        carouselMotor.setPower(CarsoualMove);
        steps = 0;
        state = State.HOLDING;
        fault = "";
    }
    // Intake control
    public void adjustIntake(double intakePower) {
        intakeMotor.setPower(intakePower);
    }
    //VARIABLE
    public static final double CPMR = 537.7;
    public static final int PocketCount = 3;
    public static final double CPPocket = CPMR/PocketCount;
    public static final double DegPC = 360/CPMR;
    public static int Forward = +1;
    public static double CarsoualMove = .35;
    public static int ArmedPositC = 2;
    public static double BrakeVelo = 20;
    public static int CarsoualJAMMED_MS = 1500;
    public int Objective(int MATH) {
        return Forward * (int) Math.round(MATH *  CPPocket);
    }
    public void step(){
        if (state != State.HOLDING) return;
        steps++;
        carouselMotor.setTargetPosition(target(steps));
        carouselMotor.setPower(CarsoualMove);
        moveTimer.reset();
        state = State.MOVING;
    }
}
