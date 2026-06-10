package pe.com.limago.reports.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.com.limago.reports.entity.CitizenReport;

public interface CitizenReportRepository extends JpaRepository<CitizenReport, java.util.UUID> {
}
