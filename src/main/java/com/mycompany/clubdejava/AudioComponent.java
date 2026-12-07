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
    
    
    
}
