package progetto.model;

public class CastleGate extends WorldObject implements Interactable {
	
	private boolean open = false;
	private Box interactRange;
	
    public CastleGate(int tileWorldX, int tileWorldY, int width, int height) {
        super(tileWorldX, tileWorldY, width, height);
        this.interactRange = new Box(this.tileWorldX - 10, this.tileWorldY - 10, this.width + 20, this.height + 20);
    }
    
    public void openGate() {
    	this.open = true;
    }
    public boolean isOpen() {
    	return this.open;
    }
	public Box getInteractRange() {
        return this.interactRange;
    }
}
