package br.com.etec.descarte.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "descarte_eletronico")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DescarteEletronico {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "A matrícula do aluno é obrigatória.")
    @Size(max = 20, message = "A matrícula deve ter no máximo 20 caracteres.")
    @Column(name = "matricula_aluno", nullable = false, length = 20)
    private String matriculaAluno;

    @NotBlank(message = "O tipo do item é obrigatório.")
    @Pattern(regexp = "BATERIA|CABO|PLACA|CELULAR_ANTIGO",
            message = "Tipo inválido. Use BATERIA, CABO, PLACA ou CELULAR_ANTIGO.")
    @Column(name = "tipo_item", nullable = false, length = 20)
    private String tipoItem;

    @NotNull(message = "O peso é obrigatório.")
    @Positive(message = "O peso deve ser maior que zero.")
    @Column(name = "peso_gramas", nullable = false)
    private Double pesoGramas;

    @Column(name = "pontos_gerados", nullable = false)
    private Integer pontosGerados;

    @Column(name = "validado", nullable = false)
    private Boolean validado;
}