package com.gimnasio.ms_membresias.entity;

import java.io.Serializable;
import java.util.Objects;
import jakarta.persistence.*;

@Entity
@Table(name = "tipo_membresia_actividad")
public class TipoMembresiaActividad {
    public enum PeriodoLimite { Semana, Mes, Vigencia }

    @Embeddable
    public static class Id implements Serializable {
        @Column(name = "id_tipo_membresia")
        private Long tipoMembresiaId;
        @Column(name = "id_actividad")
        private Long actividadId;

        public Id() {}
        public Id(Long tipoMembresiaId, Long actividadId) {
            this.tipoMembresiaId = tipoMembresiaId;
            this.actividadId = actividadId;
        }
        public Long getTipoMembresiaId() { return tipoMembresiaId; }
        public Long getActividadId() { return actividadId; }
        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Id id)) return false;
            return Objects.equals(tipoMembresiaId, id.tipoMembresiaId)
                && Objects.equals(actividadId, id.actividadId);
        }
        @Override
        public int hashCode() { return Objects.hash(tipoMembresiaId, actividadId); }
    }

    @EmbeddedId
    private Id id = new Id();

    @MapsId("tipoMembresiaId")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_tipo_membresia")
    private TipoMembresia tipoMembresia;

    @MapsId("actividadId")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_actividad")
    private Actividad actividad;

    private Integer limite;

    @Enumerated(EnumType.STRING)
    @Column(name = "periodo_limite")
    private PeriodoLimite periodoLimite;

    public Id getId() { return id; }
    public TipoMembresia getTipoMembresia() { return tipoMembresia; }
    public void setTipoMembresia(TipoMembresia t) { this.tipoMembresia = t; this.id.tipoMembresiaId = t.getId(); }
    public Actividad getActividad() { return actividad; }
    public void setActividad(Actividad a) { this.actividad = a; this.id.actividadId = a.getId(); }
    public Integer getLimite() { return limite; }
    public void setLimite(Integer limite) { this.limite = limite; }
    public PeriodoLimite getPeriodoLimite() { return periodoLimite; }
    public void setPeriodoLimite(PeriodoLimite periodoLimite) { this.periodoLimite = periodoLimite; }
}
