package pe.com.limago.datalake.mapper;

import org.mapstruct.Mapper;
import pe.com.limago.datalake.dto.DataLakeFileDTO;
import pe.com.limago.datalake.entity.DataLakeFile;

import java.util.List;

@Mapper(componentModel = "spring")
public interface DataLakeFileMapper {
    DataLakeFileDTO toDto(DataLakeFile entity);
    List<DataLakeFileDTO> toDtoList(List<DataLakeFile> entities);
}
