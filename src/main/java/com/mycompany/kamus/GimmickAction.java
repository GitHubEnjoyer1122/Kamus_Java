package com.mycompany.kamus;

import javax.swing.JFrame;

@FunctionalInterface
public interface GimmickAction {
    void execute(JFrame parentFrame, SlangEntry entry);
}