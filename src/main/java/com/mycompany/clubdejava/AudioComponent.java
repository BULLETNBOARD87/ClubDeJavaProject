package com.mycompany.clubdejava;

import com.almasb.fxgl.dsl.FXGL;
import com.almasb.fxgl.entity.component.Component;



/**
 *
 * @author super
 */
public class AudioComponent extends Component {
    
    private static final String LAUNCH_SOUND = "launch.wav";
    private static final String GOAL_SOUND = "goal.wav";

    private BallComponent ball;

    private boolean wasStopped = true;
    private boolean wasSunk = false;
    
    @Override
    public void onUpdate(double tpf) {
        if (ball == null) {
            ball = entity.getComponent(BallComponent.class);
        }

        boolean stopped = ball.isStopped();
        boolean sunk = ball.isSunk();

        if (sunk && !wasSunk) {
            playGoal();
        } else if (wasStopped && !stopped && !sunk) {
            playLaunch();
        }

        wasStopped = stopped;
        wasSunk = sunk;
    }

    public void playLaunch() {
        FXGL.play(LAUNCH_SOUND);
    }

    public void playGoal() {
        FXGL.play(GOAL_SOUND);
    }
    
}
