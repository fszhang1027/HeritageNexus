package com.sheng.heritagenexus.converter;

import com.sheng.heritagenexus.dto.*;
import com.sheng.heritagenexus.entity.*;
import com.sheng.heritagenexus.vo.*;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface AccountConverter {
    AdminVO toView(Admin value);
    Admin toEntity(AdminDTO value);
    @Mapping(target = "passWord", ignore = true)
    @Mapping(target = "userName", ignore = true)
    Admin toProfile(AdminDTO value);

    UserVO toView(User value);
    User toEntity(UserDTO value);
    @Mapping(target = "passWord", ignore = true)
    @Mapping(target = "userName", ignore = true)
    User toProfile(UserDTO value);

    FeedbackVO toView(Feedback value);
    Feedback toEntity(FeedbackDTO value);

    Account toAccount(LoginDTO value);
    Account toAccount(PasswordDTO value);
    UserDTO toRegistration(RegisterDTO value);
    LoginVO toLogin(Admin value);
    LoginVO toLogin(User value);
}
