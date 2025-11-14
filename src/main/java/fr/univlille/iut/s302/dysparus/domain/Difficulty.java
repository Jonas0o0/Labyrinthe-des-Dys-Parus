package fr.univlille.iut.s302.dysparus.domain;

public enum Difficulty {
    Easy(10),
	Normal(20),
	Hard(30);

	private final double DIF;
	
	Difficulty (double dif){
		this.DIF=dif;
	}

    public double getDif(){
		return this.DIF;
	}
}
