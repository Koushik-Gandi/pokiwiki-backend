package com.dev.pokiwiki.backend.pokemon;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

@Embeddable
public class BaseStats {

	@Column(name = "hp", nullable = false)
	private int hp;

	@Column(name = "attack", nullable = false)
	private int attack;

	@Column(name = "defense", nullable = false)
	private int defense;

	@Column(name = "sp_attack", nullable = false)
	private int specialAttack;

	@Column(name = "sp_defense", nullable = false)
	private int specialDefense;

	@Column(name = "speed", nullable = false)
	private int speed;

	protected BaseStats() {
	}

	public BaseStats(int hp, int attack, int defense, int specialAttack, int specialDefense, int speed) {
		this.hp = hp;
		this.attack = attack;
		this.defense = defense;
		this.specialAttack = specialAttack;
		this.specialDefense = specialDefense;
		this.speed = speed;
	}

	public int getHp() {
		return hp;
	}

	public int getAttack() {
		return attack;
	}

	public int getDefense() {
		return defense;
	}

	public int getSpecialAttack() {
		return specialAttack;
	}

	public int getSpecialDefense() {
		return specialDefense;
	}

	public int getSpeed() {
		return speed;
	}

}
