package com.gimnasio.ms_membresias.entity;

import java.io.Serializable;
import java.util.Objects;
import jakarta.persistence.*;

@Entity
@Table(name = "tipo_membresia_beneficio")
public class TipoMembresiaBeneficio {

    @Embeddable
    public static class Id implements Serializable {
        @Column(name = "id_tipo_membresia")
        private Long tipoMembresiaId;
        @Column(name = "id_beneficio")
        private Long beneficioId;

        public Id() {}
        public Id(Long tipoMembresiaId, Long beneficioId) {
            this.tipoMembresiaId = tipoMembresiaId;
            this.beneficioId = beneficioId;
        }
        public Long getTipoMembresiaId() { return tipoMembresiaId; }
        public Long getBeneficioId() { return beneficioId; }
        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Id id)) return false;
            return Objects.equals(tipoMembresiaId, id.tipoMembresiaId)
                && Objects.equals(beneficioId, id.beneficioId);
        }
        @Override
        public int hashCode() { return Objects.hash(tipoMembresiaId, beneficioId); }
    }

    @EmbeddedId
    private Id id = new Id();

    @MapsId("tipoMembresiaId")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_tipo_membresia")
    private TipoMembresia tipoMembresia;

    @MapsId("beneficioId")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_beneficio")
    private Beneficio beneficio;

    @Column(length = 50)
    private String cantidad;

    public Id getId() { return id; }
    public TipoMembresia getTipoMembresia() { return tipoMembresia; }
    public void setTipoMembresia(TipoMembresia t) { this.tipoMembresia = t; this.id.tipoMembresiaId = t.getId(); }
    public Beneficio getBeneficio() { return beneficio; }
    public void setBeneficio(Beneficio b) { this.beneficio = b; this.id.beneficioId = b.getId(); }
    public String getCantidad() { return cantidad; }
    public void setCantidad(String cantidad) { this.cantidad = cantidad; }
}