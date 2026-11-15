package modele;

public class Case {

	private final int x;
	private final int y;
	private boolean obstacle;
	
	public int getX() {
		return x;
	}

	public int getY() {
		return y;
	}

	public boolean isObstacle() { return obstacle; }

	public void setObstacle(boolean obstacle) { this.obstacle = obstacle; }
	
	public Case(int x, int y) {
		this.x = x;
		this.y = y;
	}
}
