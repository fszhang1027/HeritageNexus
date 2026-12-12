package com.sheng.heritagenexus.converter;

import com.sheng.heritagenexus.dto.*;
import com.sheng.heritagenexus.entity.*;
import com.sheng.heritagenexus.vo.*;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface ContentConverter {
    HeritageVO toView(Heritage value);
    Heritage toEntity(HeritageDTO value);

    CarouselVO toView(Carousel value);
    Carousel toEntity(CarouselDTO value);

    ClassifyVO toView(Classify value);
    Classify toEntity(ClassifyDTO value);

    NewsVO toView(News value);
    News toEntity(NewsDTO value);

    PromoteVO toView(Promote value);
    Promote toEntity(PromoteDTO value);

    NoticeVO toView(Notice value);
    Notice toEntity(NoticeDTO value);
}
