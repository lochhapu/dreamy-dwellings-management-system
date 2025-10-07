/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package com.dreamydwlellings.dreamy.dwellings.system;

import javax.swing.SwingUtilities;

/**
 *
 * @author loch
 */
public class DreamyDwellingsSystem {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            // Create and show the login form
            LoginForm loginForm = new LoginForm();
            loginForm.setVisible(true);
        });    
    }
}
