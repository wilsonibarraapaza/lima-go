package pe.com.limago.datalake.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.com.limago.datalake.dto.EtlJobDTO;
import pe.com.limago.datalake.entity.EtlJob;
import pe.com.limago.datalake.mapper.EtlJobMapper;
import pe.com.limago.datalake.repository.EtlJobRepository;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class EtlJobService {

    private final EtlJobRepository etlJobRepository;
    private final EtlJobMapper etlJobMapper;

    @Transactional(readOnly = true)
    public List<EtlJobDTO> getAllJobs() {
        return etlJobMapper.toDtoList(etlJobRepository.findAll());
    }

    @Transactional
    public EtlJobDTO startSimulatedJob(String jobName, String sourceZone, String targetZone) {
        EtlJob job = new EtlJob();
        job.setJobName(jobName);
        job.setSourceZone(sourceZone);
        job.setTargetZone(targetZone);
        job.setStatus("RUNNING");
        job.setStartedAt(LocalDateTime.now());
        
        job = etlJobRepository.save(job);
        return etlJobMapper.toDto(job);
    }
}
