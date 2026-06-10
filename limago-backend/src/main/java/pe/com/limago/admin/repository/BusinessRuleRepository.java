package pe.com.limago.admin.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.com.limago.admin.entity.BusinessRule;

public interface BusinessRuleRepository extends JpaRepository<BusinessRule, Long> {
}
