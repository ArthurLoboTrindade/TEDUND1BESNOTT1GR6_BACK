package br.ucsal.scmaf.ponto.domain;

import java.util.Objects;

import jakarta.persistence.Embeddable;

@Embeddable
public class Coordenadas {

	private Double latitude;
	private Double longitude;

	protected Coordenadas() {
	}

	public Coordenadas(Double latitude, Double longitude) {
		this.latitude = latitude;
		this.longitude = longitude;
	}

	public Double getLatitude() {
		return latitude;
	}

	public Double getLongitude() {
		return longitude;
	}

	@Override
	public boolean equals(Object o) {
		if (this == o) {
			return true;
		}
		if (!(o instanceof Coordenadas outro)) {
			return false;
		}
		return Objects.equals(latitude, outro.latitude) && Objects.equals(longitude, outro.longitude);
	}

	@Override
	public int hashCode() {
		return Objects.hash(latitude, longitude);
	}
}
