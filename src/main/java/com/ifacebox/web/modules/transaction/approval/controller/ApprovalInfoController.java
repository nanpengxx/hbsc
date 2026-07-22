package com.ifacebox.web.modules.transaction.approval.controller;
import com.ifacebox.web.admin.controller.BaseViewController;
import com.ifacebox.web.common.annotation.UserAgentRequest;
import com.ifacebox.web.common.model.BaseResponse;
import com.ifacebox.web.common.model.ModelResponse;
import com.ifacebox.web.common.model.StatusResponse;
import com.ifacebox.web.common.model.UserAgent;
import com.ifacebox.web.config.OsConfig;
import com.ifacebox.web.modules.resource.utils.BaseUtils;
import com.ifacebox.web.modules.transaction.approval.model.ApprovalInfo;
import com.ifacebox.web.modules.transaction.approval.service.ApprovalInfoService;
import org.springframework.stereotype.Controller;
import org.springframework.util.ObjectUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.ModelAndView;
import javax.annotation.Resource;
import java.io.File;
import java.util.List;

@Controller
public class ApprovalInfoController extends BaseViewController {

    @Resource
    public ApprovalInfoService approvalInfoService;
    @Resource
    public OsConfig config;

    @GetMapping("/views/transaction/approval_info.html")
    public ModelAndView info(@UserAgentRequest UserAgent userAgent) {
        ModelAndView modelAndView = new ModelAndView();
        if (!permissionManager.hasPermission(userAgent)) {
            modelAndView.setViewName(VIEWS_ADMIN_LOGOUT);
            return modelAndView;
        }
        modelAndView.setViewName("views/transaction/approval/approval_info");
        return modelAndView;
    }

    @GetMapping("/views/transaction/approval_cc.html")
    public ModelAndView cc(@UserAgentRequest UserAgent userAgent) {
        ModelAndView modelAndView = new ModelAndView();
        if (!permissionManager.hasPermission(userAgent)) {
            modelAndView.setViewName(VIEWS_ADMIN_LOGOUT);
            return modelAndView;
        }
        modelAndView.setViewName("views/transaction/approval/approval_cc");
        return modelAndView;
    }

    @GetMapping("/views/transaction/approval_afoot.html")
    public ModelAndView afoot(@UserAgentRequest UserAgent userAgent) {
        ModelAndView modelAndView = new ModelAndView();
        if (!permissionManager.hasPermission(userAgent)) {
            modelAndView.setViewName(VIEWS_ADMIN_LOGOUT);
            return modelAndView;
        }
        modelAndView.setViewName("views/transaction/approval/approval_afoot");
        return modelAndView;
    }

    @GetMapping("/views/transaction/approval_involved.html")
    public ModelAndView involved(@UserAgentRequest UserAgent userAgent) {
        ModelAndView modelAndView = new ModelAndView();
        if (!permissionManager.hasPermission(userAgent)) {
            modelAndView.setViewName(VIEWS_ADMIN_LOGOUT);
            return modelAndView;
        }
        modelAndView.setViewName("views/transaction/approval/approval_involved");
        return modelAndView;
    }

    @GetMapping("/transaction/approval/info_list.json")
    @ResponseBody
    public ModelResponse<List<ApprovalInfo>> infoList(@UserAgentRequest UserAgent userAgent,ApprovalInfo approvalInfo) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new ModelResponse<>(StatusResponse.LOGOUT);
        }
        approvalInfo.setCreateUser(userAgent.getMasterUser().getUsername());
        return new ModelResponse<>(StatusResponse.SUCCESS, approvalInfoService.total(approvalInfo), approvalInfoService.query(approvalInfo));
    }

    @GetMapping("/transaction/approval/cc_list.json")
    @ResponseBody
    public ModelResponse<List<ApprovalInfo>> ccList(@UserAgentRequest UserAgent userAgent,ApprovalInfo approvalInfo) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new ModelResponse<>(StatusResponse.LOGOUT);
        }
        approvalInfo.setCcPersonnelStr("@"+userAgent.getMasterUser().getUsername()+"#");
        return new ModelResponse<>(StatusResponse.SUCCESS, approvalInfoService.total(approvalInfo), approvalInfoService.query(approvalInfo));
    }

    @GetMapping("/transaction/approval/afoot_list.json")
    @ResponseBody
    public ModelResponse<List<ApprovalInfo>> afootList(@UserAgentRequest UserAgent userAgent,ApprovalInfo approvalInfo) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new ModelResponse<>(StatusResponse.LOGOUT);
        }
        approvalInfo.setAfootUser("@"+userAgent.getMasterUser().getUsername()+"#");
        approvalInfo.setApprovalStatus(ApprovalInfo.WAIT_STATUS);
        return new ModelResponse<>(StatusResponse.SUCCESS, approvalInfoService.total(approvalInfo), approvalInfoService.query(approvalInfo));
    }

    @GetMapping("/transaction/approval/involved_list.json")
    @ResponseBody
    public ModelResponse<List<ApprovalInfo>> involvedList(@UserAgentRequest UserAgent userAgent,ApprovalInfo approvalInfo) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new ModelResponse<>(StatusResponse.LOGOUT);
        }
        approvalInfo.setInvolvedUser("@"+userAgent.getMasterUser().getUsername()+"#");
        return new ModelResponse<>(StatusResponse.SUCCESS, approvalInfoService.total(approvalInfo), approvalInfoService.query(approvalInfo));
    }

    @PostMapping("/transaction/approval/info_save.json")
    @ResponseBody
    public BaseResponse infoSave(@UserAgentRequest UserAgent userAgent, ApprovalInfo approvalInfo) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new ModelResponse<>(StatusResponse.LOGOUT);
        }
        if (ObjectUtils.isEmpty(approvalInfo.getExPersonnel())) {
            return new BaseResponse(StatusResponse.DELETE_FAIL, "审批人不能为空！");
        }
        if(approvalInfoService.save(approvalInfo,userAgent.getMasterUser())){
            return new BaseResponse(StatusResponse.SUCCESS);
        }else{
            return new BaseResponse(StatusResponse.SAVE_FAIL, "入库异常！");
        }
    }

    @PostMapping("/transaction/approval/file_save.json")
    @ResponseBody
    public BaseResponse fileSave(@RequestParam("file") MultipartFile multipartFile, @UserAgentRequest UserAgent userAgent, ApprovalInfo approvalInfo) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new ModelResponse<>(StatusResponse.LOGOUT);
        }
        String fileName = multipartFile.getOriginalFilename();
        if(fileName.contains(",")){
            return new BaseResponse(StatusResponse.SAVE_FAIL, "文件名字中不允许出现特殊字符【,】！");
        }
        //文件目录不存在
        String saveFolderPath = config.rootPath + config.annexPath+approvalInfo.getApprovalId()+"/";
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

    @DeleteMapping("/transaction/approval/info_revoke.json")
    @ResponseBody
    public BaseResponse infoDelete(@UserAgentRequest UserAgent userAgent, @RequestParam String approvalId) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new BaseResponse(StatusResponse.LOGOUT);
        }
        ApprovalInfo approvalInfo = approvalInfoService.queryById(approvalId);
        if (ObjectUtils.isEmpty(approvalInfo)) {
            return new BaseResponse(StatusResponse.DELETE_FAIL, "审批不存在！");
        }
        if(approvalInfo.getApprovalStatus().equals(ApprovalInfo.REVLKE_STATUS)){
            return new BaseResponse(StatusResponse.DELETE_FAIL, "申请已撤销成功，无需重复操作！");
        }
        try {
            if(approvalInfoService.revoke(approvalId)){
                return new BaseResponse(StatusResponse.SUCCESS);
            }else{
                return new BaseResponse(StatusResponse.DELETE_FAIL);
            }
        }catch (Exception e){
            return new BaseResponse(StatusResponse.DELETE_FAIL);
        }
    }

    @PostMapping("/transaction/approval/examine_save.json")
    @ResponseBody
    public BaseResponse examineSave(@UserAgentRequest UserAgent userAgent, ApprovalInfo approvalInfo) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new ModelResponse<>(StatusResponse.LOGOUT);
        }
        ApprovalInfo dbInfo = approvalInfoService.queryById(approvalInfo.getApprovalId());
        if (ObjectUtils.isEmpty(dbInfo)) {
            return new BaseResponse(StatusResponse.UPDATE_FAIL, "审批不存在！");
        }
        if(dbInfo.getApprovalStatus().equals(ApprovalInfo.REVLKE_STATUS)){
            return new BaseResponse(StatusResponse.UPDATE_FAIL, "当前申请已撤销,无需审批！");
        }
        String nowUser = "@"+userAgent.getMasterUser().getUsername()+"#";
        if(!nowUser.equals(dbInfo.getAfootUser())){
            return new BaseResponse(StatusResponse.UPDATE_FAIL, "用户没有审批权限！");
        }
        if(approvalInfoService.Examine(approvalInfo,dbInfo)){
            return new BaseResponse(StatusResponse.SUCCESS);
        }else{
            return new BaseResponse(StatusResponse.SAVE_FAIL, "入库异常！");
        }
    }
}
