package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;

public class Catapult26 {


    // Shooter motors
    public DcMotorEx catapultMotor;

    public void init(HardwareMap hardwareMap) {
        // Hardware mapping
        catapultMotor = hardwareMap.get(DcMotorEx.class, "catapult");
        catapultMotor.setDirection(DcMotor.Direction.REVERSE);
        catapultMotor.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        catapultMotor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        catapultMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);
        catapultMotor.setPower(0);
    }
    private static final int    REST_POSITION     = 0;
    private static final int    COCKED_POSITION   = 270;   // ticks = degrees/360 * 537.7 * gear ratio
    private static final double COCK_POWER        = 0.8;   // fights the 3 bands
    private static final double HOLD_POWER        = 0.35;  // just enough to hold; lower = less heat
    private static final double UNLOAD_POWER      = 0.3;   // slow, controlled let-down
    private static final int    TOLERANCE         = 8;     // ticks counted as "arrived"

    private static final double COCK_TIMEOUT_S    = 3.0;   // stall protection while winding
    private static final double RELEASE_MIN_S     = 0.30;  // ignore settle checks right after release
    private static final double SETTLE_TIMEOUT_S  = 1.5;   // give up waiting for the arm to stop
    private static final int    REST_TOLERANCE    = 40;    // "near rest" window after a throw
    private static final double SETTLE_VELOCITY   = 25;    // ticks/sec counted as "stopped"
    private static final boolean REZERO_AT_REST   = true;  // re-zero encoder each time it rests on the stop
    public enum State { REST, COCKING, COCKED, FIRING, UNLOADING }

    public void driveTo(int target, double power) {
        catapultMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        catapultMotor.setTargetPosition(target);
        catapultMotor.setMode(DcMotor.RunMode.RUN_TO_POSITION);
        catapultMotor.setPower(power);
    }
    public void setPower(double power) {
        catapultMotor.setPower(power);
    }
    public void release() {
        catapultMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT); // float first
        catapultMotor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);          // leave RUN_TO_POSITION
        catapultMotor.setPower(0);
    }
    public void rest(boolean rezeroEncoder) {
        catapultMotor.setPower(0);
        catapultMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);
        if (rezeroEncoder) catapultMotor.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        catapultMotor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
    }

    public boolean isAtTarget(int tolerance) {
        return Math.abs(catapultMotor.getCurrentPosition() - catapultMotor.getTargetPosition()) <= tolerance;
    }

    public int    getPosition() { return catapultMotor.getCurrentPosition(); }
    public double getVelocity() { return catapultMotor.getVelocity(); }
}
