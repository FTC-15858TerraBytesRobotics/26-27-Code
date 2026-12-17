package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;

public class intake26 {

    //Intake motors
    private DcMotor intakeMotor;
    public DcMotorEx carouselMotor;

    public void init(HardwareMap hardwareMap) {
        // Hardware mapping
        intakeMotor = hardwareMap.get(DcMotor.class, "intake");
        carouselMotor = hardwareMap.get(DcMotorEx.class, "carousel");

        // Motor directions
        intakeMotor.setDirection(DcMotor.Direction.FORWARD);
        carouselMotor.setDirection(DcMotor.Direction.FORWARD);
        carouselMotor.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        carouselMotor.setTargetPosition(0);
        carouselMotor.setMode(DcMotor.RunMode.RUN_TO_POSITION);
        carouselMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        carouselMotor.setPower(0);
        carouselMotor.setDirection(DcMotor.Direction.REVERSE); // flip if it spins the wrong way
    }

    // Intake control
    public void adjustIntake(double intakePower) {
        intakeMotor.setPower(intakePower);
    }

    private static final double CAROUSEL_TICKS_PER_REV = 537.7;
    private static final int    CAROUSEL_SLOTS          = 3;
    private static final double CAROUSEL_POWER          = 0.5;
    private static final int    CAROUSEL_NUDGE_TICKS    = 4;

    private int carouselTarget = 0;
    private int carouselSlot = 0;

    public void indexCarousel(int direction) {
        if (isCarouselBusy()) return;

        int ticksPerSlot = (int) Math.round(CAROUSEL_TICKS_PER_REV / CAROUSEL_SLOTS);
        carouselTarget += direction * ticksPerSlot;   // accumulate target so rounding/drift doesn't build up
        carouselSlot = Math.floorMod(carouselSlot + direction, CAROUSEL_SLOTS);

        carouselMotor.setTargetPosition(carouselTarget);
        carouselMotor.setMode(DcMotor.RunMode.RUN_TO_POSITION);
        carouselMotor.setPower(CAROUSEL_POWER);
    }

    public void nudgeCarousel(int direction) {
        if (isCarouselBusy()) return;
        carouselTarget += direction * CAROUSEL_NUDGE_TICKS;
        carouselMotor.setTargetPosition(carouselTarget);
        carouselMotor.setMode(DcMotor.RunMode.RUN_TO_POSITION);
        carouselMotor.setPower(CAROUSEL_POWER);
    }

    public void updateCarousel() {
        if (!carouselMotor.isBusy()) {
            carouselMotor.setPower(0);
        }
    }

    public boolean isCarouselBusy()      { return carouselMotor.isBusy(); }
    public int     getCarouselSlot()     { return carouselSlot; }
    public int     getCarouselPosition() { return carouselMotor.getCurrentPosition(); }
    public int     getCarouselTarget()   { return carouselTarget; }
}
}
