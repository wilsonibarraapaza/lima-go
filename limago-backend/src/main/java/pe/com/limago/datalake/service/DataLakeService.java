package pe.com.limago.datalake.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.com.limago.datalake.dto.DataLakeFileDTO;
import pe.com.limago.datalake.entity.DataLakeFile;
import pe.com.limago.datalake.mapper.DataLakeFileMapper;
import pe.com.limago.datalake.repository.DataLakeFileRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DataLakeService {

    private final DataLakeFileRepository dataLakeFileRepository;
    private final DataLakeFileMapper dataLakeFileMapper;

    @Transactional(readOnly = true)
    public List<DataLakeFileDTO> getAllFiles() {
        return dataLakeFileMapper.toDtoList(dataLakeFileRepository.findAll());
    }

    @Transactional
    public DataLakeFileDTO registerFile(String zone, String datasetName, String filePath, String format, Integer records) {
        DataLakeFile file = new DataLakeFile();
        file.setZone(zone);
        file.setDatasetName(datasetName);
        file.setFilePath(filePath);
        file.setFileFormat(format);
        file.setRecordsCount(records != null ? records : 0);
        file.setStatus("CREATED");
        
        file = dataLakeFileRepository.save(file);
        return dataLakeFileMapper.toDto(file);
    }
}
