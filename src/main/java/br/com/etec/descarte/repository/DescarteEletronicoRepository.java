package br.com.etec.descarte.repository;

import br.com.etec.descarte.model.DescarteEletronico;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DescarteEletronicoRepository extends JpaRepository<DescarteEletronico, Long> {
}