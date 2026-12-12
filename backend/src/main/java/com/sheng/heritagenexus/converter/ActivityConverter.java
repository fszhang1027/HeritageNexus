package com.sheng.heritagenexus.converter;

import com.sheng.heritagenexus.dto.*;
import com.sheng.heritagenexus.entity.*;
import com.sheng.heritagenexus.vo.*;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface ActivityConverter {
    ActivityVO toView(Activity value);
    Activity toEntity(ActivityDTO value);

    EnrollVO toView(Enroll value);

    CollectVO toView(Collect value);
    Collect toEntity(CollectDTO value);

    EvaluateVO toView(Evaluate value);
}
