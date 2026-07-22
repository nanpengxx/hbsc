package com.ifacebox.web.modules.transaction.material.controller;

import cn.hutool.core.util.ObjectUtil;
import com.ifacebox.web.admin.controller.BaseViewController;
import com.ifacebox.web.admin.master.model.MasterUserTypeEnum;
import com.ifacebox.web.common.annotation.UserAgentRequest;
import com.ifacebox.web.common.config.OssConfig;
import com.ifacebox.web.common.manager.OssUtils;
import com.ifacebox.web.common.model.BaseResponse;
import com.ifacebox.web.common.model.ModelResponse;
import com.ifacebox.web.common.model.StatusResponse;
import com.ifacebox.web.common.model.UserAgent;
import com.ifacebox.web.config.OsConfig;
import com.ifacebox.web.modules.advertiser.model.Qualification;
import com.ifacebox.web.modules.advertiser.service.QualificationService;
import com.ifacebox.web.modules.resource.utils.BaseUtils;
import com.ifacebox.web.modules.resource.utils.FileUtil;
import com.ifacebox.web.modules.transaction.material.model.MaterialInfo;
import com.ifacebox.web.modules.transaction.material.service.MaterialWebService;
import com.ifacebox.web.modules.transaction.order.model.OrderInfo;
import com.ifacebox.web.modules.transaction.order.service.OrderInfoService;
import org.springframework.stereotype.Controller;
import org.springframework.util.ObjectUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.ModelAndView;

import javax.annotation.Resource;
import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Controller
public class MaterialWebController extends BaseViewController {
    public static String zizhiPath = "qualifications/";
    @Resource
    public MaterialWebService materialWebService;
    @Resource
    public OrderInfoService orderInfoService;
    @Resource
    public OsConfig config;
    @Resource
    public OssConfig ossConfig;
    @Resource
    public OssUtils ossUtils;
    @Resource
    public QualificationService qualificationService;

    @GetMapping("/views/transaction/material_info.html")
    public ModelAndView logger(@UserAgentRequest UserAgent userAgent) {
        ModelAndView modelAndView = new ModelAndView();
        if (!permissionManager.hasPermission(userAgent)) {
            modelAndView.setViewName(VIEWS_ADMIN_LOGOUT);
            return modelAndView;
        }
        modelAndView.setViewName("views/transaction/material/material_info");
        return modelAndView;
    }

    @GetMapping("/views/transaction/material_examine.html")
    public ModelAndView examine(@UserAgentRequest UserAgent userAgent) {
        ModelAndView modelAndView = new ModelAndView();
        if (!permissionManager.hasPermission(userAgent)) {
            modelAndView.setViewName(VIEWS_ADMIN_LOGOUT);
            return modelAndView;
        }
        modelAndView.setViewName("views/transaction/material/material_examine");
        return modelAndView;
    }

    @PostMapping("/transaction/material/save.json")
    @ResponseBody
    public BaseResponse save(@RequestParam("file") MultipartFile multipartFile, @UserAgentRequest UserAgent userAgent, MaterialInfo materialInfo) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new ModelResponse<>(StatusResponse.LOGOUT);
        }
        //企业资质,未上传
        Qualification qualification = qualificationService.queryQualificationByUserId(userAgent.getMasterUser().getId()+"");
        //广告主用户,必须要求上传企业资质
        if(userAgent.getMasterUser().getType().equals(MasterUserTypeEnum.TYPE_AD.getType())){
            if (!ObjectUtil.isNotEmpty(qualification)){
                return new BaseResponse(StatusResponse.SAVE_FAIL, "请先上传企业资质！暂不可上传!");
            }
            if (!"1".equals(qualification.getStatus())){
                return new BaseResponse(StatusResponse.SAVE_FAIL, "企业资质审核未通过！暂不可上传!");
            }
        }

        if (multipartFile.isEmpty()) {
            return new BaseResponse(StatusResponse.SAVE_FAIL, "请先上传广告文件！");
        }
        String fileName = multipartFile.getOriginalFilename();
        String fileExt = null;
        if (fileName!=null){
            fileExt = fileName.substring(fileName.lastIndexOf(".")).toLowerCase();
        }
        //判断格式
        String adsType;
        if (Arrays.asList(MaterialInfo.IMAGE_EXT).contains(fileExt)){
            adsType = MaterialInfo.IMAGE_TYPE;
        }else if(Arrays.asList(MaterialInfo.VIDEO_EXT).contains(fileExt)){
            adsType = MaterialInfo.VIDEO_TYPE;
        }else{
            return new BaseResponse(StatusResponse.SAVE_FAIL, "不支持的物料格式！");
        }
        fileName = BaseUtils.getUUID() + fileExt;
        //文件目录不存在
        String excelFolderPath = config.rootPath + config.adsPath + BaseUtils.getFolder();
        if (!BaseUtils.createFolder(excelFolderPath)||!ossUtils.createFolder(ossConfig.getOssAdsPath(),config.adsPath + BaseUtils.getFolder())) {
            return new BaseResponse(StatusResponse.SAVE_FAIL, "创建文件夹异常！");
        }
        //转存文件
        String filePath = excelFolderPath + fileName;
        File file = new File(filePath);
        try {
            multipartFile.transferTo(file);
        } catch (Exception e) {
            return new BaseResponse(StatusResponse.SAVE_FAIL, "转存文件异常！");
        }
        if (!ossUtils.uploadFile(ossConfig.getOssAdsPath(),config.adsPath + BaseUtils.getFolder()+fileName,file)){
            return new BaseResponse(StatusResponse.SAVE_FAIL, "上传OSS异常！");
        }
        materialInfo.setMaterialType(adsType);
        materialInfo.setMaterialUrl(config.adsPath+BaseUtils.getFolder()+fileName);
        materialInfo.setMaterialMd5(BaseUtils.getFileMd5(file));
        materialInfo.setMaterialSize(String.valueOf(file.length()));
        if(materialWebService.save(materialInfo,userAgent)){
            return new BaseResponse(StatusResponse.SUCCESS);
        }else{
            return new BaseResponse(StatusResponse.SAVE_FAIL, "入库异常！");
        }
    }

    @PostMapping("/transaction/creative/save.json")
    @ResponseBody
    public BaseResponse creativeSave( @UserAgentRequest UserAgent userAgent, MaterialInfo materialInfo) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new ModelResponse<>(StatusResponse.LOGOUT);
        }
        //企业资质,未上传
        Qualification qualification = qualificationService.queryQualificationByUserId(userAgent.getMasterUser().getId()+"");
        //广告主用户,必须要求上传企业资质
        if(userAgent.getMasterUser().getType().equals(MasterUserTypeEnum.TYPE_AD.getType())){
            if (!ObjectUtil.isNotEmpty(qualification)){
                return new BaseResponse(StatusResponse.SAVE_FAIL, "请先上传企业资质！暂不可上传!");
            }
            if (!"1".equals(qualification.getStatus())){
                return new BaseResponse(StatusResponse.SAVE_FAIL, "企业资质审核未通过！暂不可上传!");
            }
        }
        if(materialWebService.save(materialInfo,userAgent)){
            return new BaseResponse(StatusResponse.SUCCESS);
        }else{
            return new BaseResponse(StatusResponse.SAVE_FAIL, "入库异常！");
        }
    }

    @GetMapping("/transaction/creative/material/list.json")
    @ResponseBody
    public ModelResponse<List<String>> creativeList(@UserAgentRequest UserAgent userAgent,MaterialInfo materialInfo) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new ModelResponse<>(StatusResponse.LOGOUT);
        }
        //文件夹
        MaterialInfo db = materialWebService.queryById(materialInfo.getId());
        if(db==null||db.getMaterialUrl()==null){
            return new ModelResponse(StatusResponse.SUCCESS, (long)0, new ArrayList<String>());
        }
        List<String> list = Arrays.asList(db.getMaterialUrl().split(","));
        return new ModelResponse(StatusResponse.SUCCESS, (long)list.size(), list);
    }

    @PostMapping("/transaction/creative/material/save.json")
    @ResponseBody
    public BaseResponse materialSave(@RequestParam("file") MultipartFile multipartFile, @UserAgentRequest UserAgent userAgent, MaterialInfo materialInfo) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new ModelResponse<>(StatusResponse.LOGOUT);
        }
        MaterialInfo info =materialWebService.queryById(materialInfo.getId());
        if (ObjectUtils.isEmpty(info)) {
            return new BaseResponse(StatusResponse.DELETE_FAIL, "创意不存在！");
        }
        if(info.examineStatus==1){
            return new BaseResponse(StatusResponse.DELETE_FAIL, "创意已审核通过,不可变更物料内容!");
        }
        if (multipartFile.isEmpty()) {
            return new BaseResponse(StatusResponse.SAVE_FAIL, "请先上传物料文件！");
        }
        String fileName = multipartFile.getOriginalFilename();
        String fileExt = null;
        if (fileName!=null){
            fileExt = fileName.substring(fileName.lastIndexOf(".")).toLowerCase();
        }
        //判断格式
        String adsType;
        if (Arrays.asList(MaterialInfo.IMAGE_EXT).contains(fileExt)){
            adsType = MaterialInfo.IMAGE_TYPE;
        }else if(Arrays.asList(MaterialInfo.VIDEO_EXT).contains(fileExt)){
            adsType = MaterialInfo.VIDEO_TYPE;
        }else{
            return new BaseResponse(StatusResponse.SAVE_FAIL, "不支持的物料格式！");
        }
        //fileName = BaseUtils.getUUID() + fileExt;
        fileName = System.currentTimeMillis() + fileExt;
        //文件目录不存在
        String excelFolderPath = config.rootPath + config.adsPath + BaseUtils.getFolder()+materialInfo.getId()+"/";
        if (!BaseUtils.createFolder(excelFolderPath)||!ossUtils.createFolder(ossConfig.getOssAdsPath(),config.adsPath + BaseUtils.getFolder())) {
            return new BaseResponse(StatusResponse.SAVE_FAIL, "创建文件夹异常！");
        }
        //转存文件
        String filePath = excelFolderPath + fileName;
        File file = new File(filePath);
        try {
            multipartFile.transferTo(file);
        } catch (Exception e) {
            return new BaseResponse(StatusResponse.SAVE_FAIL, "转存文件异常！");
        }
        if (!ossUtils.uploadFile(ossConfig.getOssAdsPath(),config.adsPath + BaseUtils.getFolder()+fileName,file)){
            return new BaseResponse(StatusResponse.SAVE_FAIL, "上传OSS异常！");
        }

        if(ObjectUtils.isEmpty(info.getMaterialUrl())){
            materialInfo.setMaterialType(adsType);
            materialInfo.setMaterialUrl(config.adsPath+BaseUtils.getFolder()+materialInfo.getId()+"/"+fileName);
            materialInfo.setMaterialMd5(BaseUtils.getFileMd5(file));
            materialInfo.setMaterialSize(String.valueOf(file.length()));
        }else{
            materialInfo.setMaterialType(info.getMaterialType()+","+adsType);
            materialInfo.setMaterialUrl(info.getMaterialUrl()+","+config.adsPath+BaseUtils.getFolder()+materialInfo.getId()+"/"+fileName);
            materialInfo.setMaterialMd5(info.getMaterialMd5()+","+BaseUtils.getFileMd5(file));
            materialInfo.setMaterialSize(info.getMaterialSize()+","+String.valueOf(file.length()));
        }
        if(materialWebService.updateCreative(materialInfo)){
            return new BaseResponse(StatusResponse.SUCCESS);
        }else{
            return new BaseResponse(StatusResponse.SAVE_FAIL, "入库异常！");
        }
    }

    @DeleteMapping("/transaction/creative/material/delete.json")
    @ResponseBody
    public BaseResponse materialDelete(@UserAgentRequest UserAgent userAgent, @RequestParam Integer id,@RequestParam String name) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new BaseResponse(StatusResponse.LOGOUT);
        }
        MaterialInfo info =materialWebService.queryById(id);
        if (ObjectUtils.isEmpty(info)) {
            return new BaseResponse(StatusResponse.DELETE_FAIL, "创意不存在！");
        }
        if(info.examineStatus==1){
            return new BaseResponse(StatusResponse.DELETE_FAIL, "创意已审核通过,不可变更物料内容!");
        }
        try {
            String [] urls =  info.getMaterialUrl().split(",");
            String new_urls = null;
            String [] types =  info.getMaterialType().split(",");
            String new_types = null;
            String [] sizes =  info.getMaterialSize().split(",");
            String new_sizes = null;
            String [] md5s =  info.getMaterialMd5().split(",");
            String new_md5s = null;
            Integer index = null;
            for(int i = 0;i<urls.length;i++){
                if(urls[i].endsWith(name)){
                    index = i;
                    break;
                }
            }
            if (index==null){
                return  new BaseResponse(StatusResponse.SUCCESS);
            }
            for(int i = 0;i<urls.length;i++){
                if(i==index){
                    continue;
                }
                if(new_urls==null){
                    new_urls = urls[i];
                    new_types = types[i];
                    new_sizes = sizes[i];
                    new_md5s = md5s[i];
                }else{
                    new_urls = new_urls+","+urls[i];
                    new_types = new_types+","+types[i];
                    new_sizes = new_sizes+","+sizes[i];
                    new_md5s = new_md5s+","+md5s[i];
                }
            }

            MaterialInfo materialInfo = new MaterialInfo();
            materialInfo.setId(id);
            materialInfo.setMaterialUrl(new_urls);
            materialInfo.setMaterialType(new_types);
            materialInfo.setMaterialSize(new_sizes);
            materialInfo.setMaterialMd5(new_md5s);
            if(materialWebService.updateCreative(materialInfo)){
                return new BaseResponse(StatusResponse.SUCCESS);
            }else{
                return new BaseResponse(StatusResponse.DELETE_FAIL);
            }
        }catch (Exception e){
            return new BaseResponse(StatusResponse.DELETE_FAIL);
        }
    }

    @PostMapping("/transaction/material/zizhi/save.json")
    @ResponseBody
    public BaseResponse zizhiSave(@RequestParam("file") MultipartFile multipartFile, @UserAgentRequest UserAgent userAgent, MaterialInfo materialInfo) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new ModelResponse<>(StatusResponse.LOGOUT);
        }
        MaterialInfo info =materialWebService.queryById(materialInfo.getId());
        if (ObjectUtils.isEmpty(info)) {
            return new BaseResponse(StatusResponse.DELETE_FAIL, "物料不存在！");
        }
        if(info.examineStatus==1){
            return new BaseResponse(StatusResponse.DELETE_FAIL, "物料已审核通过,不可变更资质信息!");
        }
        if (multipartFile.isEmpty()) {
            return new BaseResponse(StatusResponse.SAVE_FAIL, "请先上传资质文件！");
        }
        String fileName = multipartFile.getOriginalFilename();
        //文件目录不存在
        String saveFolderPath = config.rootPath + config.adsPath + zizhiPath+materialInfo.getId()+"/";
        if (!BaseUtils.createFolder(saveFolderPath)){
            return new BaseResponse(StatusResponse.SAVE_FAIL, "创建文件夹异常！");
        }
        //转存文件
        String filePath = saveFolderPath + fileName;
        File file = new File(filePath);
        try {
            multipartFile.transferTo(file);
            return new BaseResponse(StatusResponse.SUCCESS,fileName);
        } catch (Exception e) {
            return new BaseResponse(StatusResponse.SAVE_FAIL, "保存文件异常！");
        }
    }

    @GetMapping("/transaction/material/list.json")
    @ResponseBody
    public ModelResponse<List<MaterialInfo>> list(@UserAgentRequest UserAgent userAgent,MaterialInfo materialInfo) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new ModelResponse<>(StatusResponse.LOGOUT);
        }
        materialInfo.setCreateUser(userAgent.getMasterUser().getId());
        return new ModelResponse<>(StatusResponse.SUCCESS, materialWebService.total(materialInfo), materialWebService.query(materialInfo));
    }

    @GetMapping("/transaction/material/examine_list.json")
    @ResponseBody
    public ModelResponse<List<MaterialInfo>> examinelist(@UserAgentRequest UserAgent userAgent,MaterialInfo materialInfo) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new ModelResponse<>(StatusResponse.LOGOUT);
        }
        return new ModelResponse<>(StatusResponse.SUCCESS, materialWebService.total(materialInfo), materialWebService.query(materialInfo));
    }

    @PutMapping("/transaction/material/examine.json")
    @ResponseBody
    public BaseResponse examine(@UserAgentRequest UserAgent userAgent, @RequestBody MaterialInfo materialInfo) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new BaseResponse(StatusResponse.LOGOUT);
        }
        materialInfo.setExamineUser(userAgent.getMasterUser().getUsername());
        if (materialInfo.getExamineStatus()==null){
            return new BaseResponse(StatusResponse.UPDATE_FAIL, "请选择审核状态");
        }
        MaterialInfo info =materialWebService.queryById(materialInfo.getId());
        if (ObjectUtils.isEmpty(info)) {
            return new BaseResponse(StatusResponse.UPDATE_FAIL, "物料不存在！");
        }
        if (materialWebService.examine(materialInfo)) {
            traceLoggerService.addTraceLogger(userAgent, "物料审核成功【{}】", materialInfo.toString());
            return new BaseResponse(StatusResponse.SUCCESS);
        } else {
            return new BaseResponse(StatusResponse.UPDATE_FAIL);
        }
    }

    @GetMapping("/transaction/material/zizhi/list.json")
    @ResponseBody
    public ModelResponse<List<String>> zizhiList(@UserAgentRequest UserAgent userAgent,MaterialInfo materialInfo) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new ModelResponse<>(StatusResponse.LOGOUT);
        }
        //文件夹
        String saveFolderPath = config.rootPath + config.adsPath + zizhiPath+materialInfo.getId()+"/";
        List<String> list = FileUtil.getAllFile(new File(saveFolderPath));
        if(list==null){
            return new ModelResponse(StatusResponse.SUCCESS, (long)0, new ArrayList<String>());
        }
        return new ModelResponse(StatusResponse.SUCCESS, (long)list.size(), list);
    }

    @DeleteMapping("/transaction/material/delete.json")
    @ResponseBody
    public BaseResponse delete(@UserAgentRequest UserAgent userAgent, @RequestParam Integer id) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new BaseResponse(StatusResponse.LOGOUT);
        }
        //订单使用中，不可删除
        if(orderInfoService.queryByMaterial(id)){
            return new BaseResponse(StatusResponse.DELETE_FAIL, "物料使用中！不可删除！");
        };
        MaterialInfo oldMaterialInfo = materialWebService.queryById(id);
        if (ObjectUtils.isEmpty(oldMaterialInfo)) {
            return new BaseResponse(StatusResponse.DELETE_FAIL, "删除的物料不存在！");
        }
        File file = new File(config.rootPath+oldMaterialInfo.materialUrl);
        if (file.exists()&&!file.delete()){
            return new BaseResponse(StatusResponse.DELETE_FAIL, "删除物料文件失败！");
        }
        if (materialWebService.delete(id)) {
            traceLoggerService.addTraceLogger(userAgent, "删除物料成功！【{}】", oldMaterialInfo.toString());
            return new BaseResponse(StatusResponse.SUCCESS);
        } else {
            return new BaseResponse(StatusResponse.DELETE_FAIL);
        }
    }

    @DeleteMapping("/transaction/material/zizhi/delete.json")
    @ResponseBody
    public BaseResponse zizhiDelete(@UserAgentRequest UserAgent userAgent, @RequestParam Integer id,@RequestParam String name) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new BaseResponse(StatusResponse.LOGOUT);
        }
        MaterialInfo info =materialWebService.queryById(id);
        if (ObjectUtils.isEmpty(info)) {
            return new BaseResponse(StatusResponse.DELETE_FAIL, "物料不存在！");
        }
        if(info.examineStatus==1){
            return new BaseResponse(StatusResponse.DELETE_FAIL, "物料已审核通过,不可变更资质信息!");
        }
        try {
            String saveFolderPath = config.rootPath + config.adsPath + zizhiPath+id+"/"+name;
            if(FileUtil.delFile(saveFolderPath)){
                return new BaseResponse(StatusResponse.SUCCESS);
            }else{
                return new BaseResponse(StatusResponse.DELETE_FAIL);
            }
        }catch (Exception e){
            return new BaseResponse(StatusResponse.DELETE_FAIL);
        }
    }
}
