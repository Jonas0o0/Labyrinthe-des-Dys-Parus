package fr.univlille.iut.s302.dysparus.domain;

public enum Difficulty {
    Easy(25),
	Normal(50),
	Hard(75);

	private final double DIF;
	
	Difficulty (double dif){
		this.DIF=dif;
	}

    public double getDif(){
		return this.DIF;
	}
}
