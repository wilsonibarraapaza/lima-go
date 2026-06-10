package pe.com.limago.datalake.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.com.limago.datalake.entity.DataLakeFile;

import java.util.UUID;

public interface DataLakeFileRepository extends JpaRepository<DataLakeFile, UUID> {
}
