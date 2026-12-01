package spielereien;

import java.awt.Color;

/**
 * stellt die Ampelfarben dar
 */
public enum Ampel {
	/**
	 * rot
	 */
	ROT(Color.RED) {
		@Override
		public Ampel getNaechstePhase() {
			return ROT_GELB;
		}
	},
	/**
	 * rot und gelb
	 */
	ROT_GELB(Color.ORANGE){
		@Override
		public Ampel getNaechstePhase() {
			return GRUEN;
		}
	},
	/**
	 * grün
	 */
	GRUEN(Color.GREEN){
		@Override
		public Ampel getNaechstePhase() {
			return Ampel.GELB;
		}
	},
	/**
	 * gelb
	 */
	GELB(Color.YELLOW){
		@Override
		public Ampel getNaechstePhase() {
			return ROT;
		}
	};
	
	private Color farbe;
	
	/* private */ Ampel(Color farbe) {
		this.farbe = farbe;
	}

	/**
	 * farbe
	 * @return farbe
	 */
	public Color getFarbe() {
		return this.farbe;
	}
	
	@Override
	public String toString() {
		String name = this.name();
		return name.charAt(0) + name.substring(1).toLowerCase();
	}
	
	/**
	 * liefert die auf this folgende Ampelphase.
	 * @return die auf this folgende Ampelphase
	 */
	public abstract Ampel getNaechstePhase();
}
