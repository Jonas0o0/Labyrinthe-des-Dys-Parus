package fr.univlille.iut.s302.dysparus.domain;

public enum Difficulty {
    Easy(50),
	Normal(75),
	Hard(100);

	private final int DIF;
	
	Difficulty (int dif){
		this.DIF=dif;
	}

    public int getDif(){
		return this.DIF;
	}
}
