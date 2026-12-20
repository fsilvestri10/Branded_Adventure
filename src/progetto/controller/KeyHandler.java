package progetto.controller;

import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;

// CONTROLLER: raccoglie l'input da tastiera e ricorda quali tasti sono premuti.
public class KeyHandler implements KeyListener {

    private boolean upPressed, downPressed, leftPressed, rightPressed, ePressed, escPressed;

    @Override
    public void keyTyped(KeyEvent e) {}

    @Override
    public void keyPressed(KeyEvent e) {
        this.setKey(e.getKeyCode(), true);
    }

    @Override
    public void keyReleased(KeyEvent e) {
        this.setKey(e.getKeyCode(), false);
    }

    private void setKey(int code, boolean pressed) {
        if (code == KeyEvent.VK_W || code == KeyEvent.VK_UP) { this.upPressed = pressed; }
        if (code == KeyEvent.VK_S || code == KeyEvent.VK_DOWN) { this.downPressed = pressed; }
        if (code == KeyEvent.VK_A || code == KeyEvent.VK_LEFT) { this.leftPressed = pressed; }
        if (code == KeyEvent.VK_D || code == KeyEvent.VK_RIGHT) { this.rightPressed = pressed; }
        if (code == KeyEvent.VK_E) { this.ePressed = pressed; }
        if (code == KeyEvent.VK_ESCAPE) { this.escPressed = pressed; }
    }

    // dimentica tutti i tasti premuti: serve quando la tastiera passa a un'altra schermata,
    // perché i rilasci avvenuti là non arrivano qui e i tasti resterebbero "incastrati"
    public void reset() {
        this.upPressed = false;
        this.downPressed = false;
        this.leftPressed = false;
        this.rightPressed = false;
        this.ePressed = false;
        this.escPressed = false;
    }

    public boolean isUpPressed() { return this.upPressed; }
    public boolean isDownPressed() { return this.downPressed; }
    public boolean isLeftPressed() { return this.leftPressed; }
    public boolean isRightPressed() { return this.rightPressed; }
    public boolean isEPressed() { return this.ePressed; }

    // ritorna true se E è premuto e lo "consuma", così una pressione vale una sola interazione
    public boolean consumeE() {
        boolean pressed = this.ePressed;
        this.ePressed = false;
        return pressed;
    }

    // come consumeE, per il tasto ESC
    public boolean consumeEsc() {
        boolean pressed = this.escPressed;
        this.escPressed = false;
        return pressed;
    }
}
