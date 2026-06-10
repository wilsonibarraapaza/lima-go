package pe.com.limago.admin.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.com.limago.admin.entity.SystemParameter;

import java.util.Optional;

public interface SystemParameterRepository extends JpaRepository<SystemParameter, Long> {
    Optional<SystemParameter> findByParamKey(String paramKey);
}
