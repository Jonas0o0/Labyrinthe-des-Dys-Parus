package fr.univlille.iut.s302.dysparus.domain;

public enum Difficulty {
    Easy(25),
	Normal(50),
	Hard(75);

	private final int DIF;
	
	Difficulty (int dif){
		this.DIF=dif;
	}

    public int getDif(){
		return this.DIF;
	}
}
