package com.ifacebox.web.modules.advertiser.controller;


import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.ifacebox.web.admin.controller.BaseBodyController;
import com.ifacebox.web.common.annotation.UserAgentRequest;
import com.ifacebox.web.common.model.BaseResponse;
import com.ifacebox.web.common.model.ModelResponse;
import com.ifacebox.web.common.model.StatusResponse;
import com.ifacebox.web.common.model.UserAgent;
import com.ifacebox.web.config.OsConfig;
import com.ifacebox.web.modules.advertiser.model.Qualification;
import com.ifacebox.web.modules.advertiser.model.QualificationQuery;
import com.ifacebox.web.modules.advertiser.model.QualificationStatusEnum;
import com.ifacebox.web.modules.advertiser.service.QualificationService;
import com.ifacebox.web.modules.resource.utils.FileUtil;
import org.springframework.stereotype.Controller;
import org.springframework.util.StringUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.io.File;
import java.util.List;
import java.util.Map;

@Controller
public class QualificationController extends BaseBodyController {

    @Resource
    OsConfig osConfig;
    @Resource
    private QualificationService qualificationService;

    @GetMapping("/ad/qualification/list.json")
    @ResponseBody
    public ModelResponse<List<Qualification>> list(@UserAgentRequest UserAgent userAgent, QualificationQuery qualificationQuery) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new ModelResponse<>(StatusResponse.LOGOUT);
        }
        return new ModelResponse<>(StatusResponse.SUCCESS, qualificationService.total(qualificationQuery, userAgent.getMasterUser()), qualificationService.isShow(userAgent.getMasterUser(), qualificationService.query(qualificationQuery, userAgent.getMasterUser())));
    }

    @GetMapping("/ad/qualification/queryByUserId.json")
    @ResponseBody
    public ModelResponse<Qualification> queryByUserId(@UserAgentRequest UserAgent userAgent) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new ModelResponse<>(StatusResponse.LOGOUT);
        }
        return new ModelResponse<>(StatusResponse.SUCCESS, qualificationService.queryQualificationByUserId(userAgent.getMasterUser().getId() + ""));
    }

    @PostMapping("/ad/qualification/save.json")
    @ResponseBody
    public BaseResponse save(@UserAgentRequest UserAgent userAgent, @RequestBody @Validated Qualification qualification) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new BaseResponse(StatusResponse.LOGOUT);
        }
        qualification.setStatus(Integer.toString(QualificationStatusEnum.DEFAULT.getStatus()));
        boolean isExist = qualificationService.queryByUserId(Integer.toString(userAgent.getMasterUser().getId())) > 0;
        //判断资质是否存在
        if (isExist) {
            return new BaseResponse(StatusResponse.SAVE_FAIL, "已添加资质，不可重复添加!");
        }
        if(ObjectUtil.isEmpty(qualification.getBusinessLicenseUrl())){
            return new BaseResponse(StatusResponse.SAVE_FAIL,"请先上传照片在进行信息提交!");
        }
        qualification.setUserId(Integer.toString(userAgent.getMasterUser().getId()));
        boolean isSuccess = qualificationService.save(qualification) > 0;
        if (isSuccess) {
            return new BaseResponse(StatusResponse.SUCCESS);
        }
        return new BaseResponse(StatusResponse.SAVE_FAIL);
    }


    @GetMapping("/ad/qualification/status.json")
    @ResponseBody
    public ModelResponse<List<Map<String, Object>>> status(@UserAgentRequest UserAgent userAgent) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new ModelResponse<>(StatusResponse.LOGOUT);
        }
        return new ModelResponse<>(StatusResponse.SUCCESS, QualificationStatusEnum.toArray());
    }


    @PutMapping("/ad/qualification/edit.json")
    @ResponseBody
    public BaseResponse edit(@UserAgentRequest UserAgent userAgent, @RequestBody @Validated Qualification qualification) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new BaseResponse(StatusResponse.LOGOUT);
        }
        if(ObjectUtil.isEmpty(qualification.getBusinessLicenseUrl())){
            return new BaseResponse(StatusResponse.SAVE_FAIL,"请先上传照片在进行信息提交!");
        }
        qualification.setStatus(Integer.toString(QualificationStatusEnum.DEFAULT.getStatus()));
        boolean isSuccess = qualificationService.edit(qualification) > 0;
        if (isSuccess) {
            return new BaseResponse(StatusResponse.SUCCESS);
        }
        return new BaseResponse(StatusResponse.SAVE_FAIL);
    }

    @PutMapping("/ad/qualification/verify.json")
    @ResponseBody
    public BaseResponse verify(@UserAgentRequest UserAgent userAgent, @RequestBody @Validated Qualification qualification) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new BaseResponse(StatusResponse.LOGOUT);
        }
        if (StringUtils.isEmpty(qualification.getStatus())) {
            return new BaseResponse(StatusResponse.SAVE_FAIL, "审核状态不可为空!");
        }
        boolean isSuccess = qualificationService.verify(qualification) > 0;
        if (isSuccess) {
            return new BaseResponse(StatusResponse.SUCCESS);
        }
        return new BaseResponse(StatusResponse.SAVE_FAIL);
    }

    @PostMapping(value = "/uploadQualification")
    @ResponseBody
    public BaseResponse updateQualification(@UserAgentRequest UserAgent userAgent, @RequestParam MultipartFile file) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new BaseResponse(StatusResponse.LOGOUT);
        }
        //根据用户ID查询资质信息
        Qualification qualification = qualificationService.queryQualificationByUserId(Integer.toString(userAgent.getMasterUser().getId()));
        File file1 = FileUtil.upload(file, osConfig.rootPath + osConfig.qualificationPath);
        if (ObjectUtil.isNotEmpty(qualification)) {
            if (StrUtil.isNotEmpty(qualification.getBusinessLicenseUrl())) {
                String oldPath = qualification.getBusinessLicenseUrl();
                //删除旧文件
                FileUtil.del(osConfig.rootPath + oldPath);
            }
        }
        return new BaseResponse(StatusResponse.SUCCESS, osConfig.qualificationPath + file1.getName());
    }

    @DeleteMapping("/ad/qualification/delete.json")
    @ResponseBody
    public BaseResponse delete(@UserAgentRequest UserAgent userAgent, @RequestParam Integer id) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new BaseResponse(StatusResponse.LOGOUT);
        }

        Qualification qualification = qualificationService.queryQualificationById(id);
        if (ObjectUtil.isEmpty(qualification)) {
            return new BaseResponse(StatusResponse.DELETE_FAIL, "记录为空,删除失败");
        }
        if (!Integer.toString(userAgent.getMasterUser().getId()).equals(qualification.getUserId())) {
            return new BaseResponse(StatusResponse.DELETE_FAIL, "只可删除自己创建的资质!");
        }
        boolean isSuccess = qualificationService.deleteById(Integer.toString(id)) > 0;
        if (isSuccess) {
            return new BaseResponse(StatusResponse.SUCCESS);
        }
        return new BaseResponse(StatusResponse.DELETE_FAIL);
    }
}
