package com.ifacebox.web.modules.transaction.contract.controller;

import com.ifacebox.web.admin.controller.BaseViewController;
import com.ifacebox.web.common.annotation.UserAgentRequest;
import com.ifacebox.web.common.model.BaseResponse;
import com.ifacebox.web.common.model.ModelResponse;
import com.ifacebox.web.common.model.StatusResponse;
import com.ifacebox.web.common.model.UserAgent;
import com.ifacebox.web.config.OsConfig;
import com.ifacebox.web.modules.resource.utils.BaseUtils;
import com.ifacebox.web.modules.resource.utils.FileUtil;
import com.ifacebox.web.modules.transaction.contract.model.ContractInfo;
import com.ifacebox.web.modules.transaction.contract.service.ContractInfoService;
import org.springframework.stereotype.Controller;
import org.springframework.util.ObjectUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.ModelAndView;

import javax.annotation.Resource;
import java.io.File;
import java.util.ArrayList;
import java.util.List;

@Controller
public class ContractInfoController extends BaseViewController {
    @Resource
    public ContractInfoService contractInfoService;
    @Resource
    public OsConfig config;

    @GetMapping("/views/transaction/contract_info.html")
    public ModelAndView logger(@UserAgentRequest UserAgent userAgent) {
        ModelAndView modelAndView = new ModelAndView();
        if (!permissionManager.hasPermission(userAgent)) {
            modelAndView.setViewName(VIEWS_ADMIN_LOGOUT);
            return modelAndView;
        }
        modelAndView.setViewName("views/transaction/contract/contract_info");
        return modelAndView;
    }

    @GetMapping("/transaction/contract/info_list.json")
    @ResponseBody
    public ModelResponse<List<ContractInfo>> infoList(@UserAgentRequest UserAgent userAgent, ContractInfo contractInfo) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new ModelResponse<>(StatusResponse.LOGOUT);
        }
        return new ModelResponse<>(StatusResponse.SUCCESS, contractInfoService.total(contractInfo), contractInfoService.query(contractInfo));
    }

    @GetMapping("/transaction/contract/file_list.json")
    @ResponseBody
    public ModelResponse<List<String>> fileList(@UserAgentRequest UserAgent userAgent,ContractInfo contractInfo) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new ModelResponse<>(StatusResponse.LOGOUT);
        }
        //文件夹
        String saveFolderPath = config.rootPath + config.contractPath+contractInfo.getId()+"/";
        List<String> list = FileUtil.getAllFile(new File(saveFolderPath));
        if(list==null){
            return new ModelResponse(StatusResponse.SUCCESS, (long)0, new ArrayList<String>());
        }
        return new ModelResponse(StatusResponse.SUCCESS, (long)list.size(), list);
    }

    @PostMapping("/transaction/contract/info_save.json")
    @ResponseBody
    public BaseResponse infoSave(@UserAgentRequest UserAgent userAgent, ContractInfo contractInfo) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new ModelResponse<>(StatusResponse.LOGOUT);
        }
        contractInfo.setCreateUser(userAgent.getMasterUser().getUsername());
        if(contractInfoService.save(contractInfo)){
            return new BaseResponse(StatusResponse.SUCCESS);
        }else{
            return new BaseResponse(StatusResponse.SAVE_FAIL, "入库异常！");
        }
    }

    @PostMapping("/transaction/contract/info_edit.json")
    @ResponseBody
    public BaseResponse infoEdit(@UserAgentRequest UserAgent userAgent, ContractInfo contractInfo) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new ModelResponse<>(StatusResponse.LOGOUT);
        }
        if(contractInfoService.edit(contractInfo)){
            return new BaseResponse(StatusResponse.SUCCESS);
        }else{
            return new BaseResponse(StatusResponse.SAVE_FAIL, "入库异常！");
        }
    }

    @PostMapping("/transaction/contract/file_save.json")
    @ResponseBody
    public BaseResponse fileSave(@RequestParam("file") MultipartFile multipartFile, @UserAgentRequest UserAgent userAgent, ContractInfo contractInfo) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new ModelResponse<>(StatusResponse.LOGOUT);
        }
        ContractInfo info =contractInfoService.queryById(contractInfo.getId());
        if (ObjectUtils.isEmpty(info)) {
            return new BaseResponse(StatusResponse.SAVE_FAIL, "合同不存在！");
        }
        String fileName = multipartFile.getOriginalFilename();
        //文件目录不存在
        String saveFolderPath = config.rootPath + config.contractPath+contractInfo.getId()+"/";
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

    @DeleteMapping("/transaction/contract/info_delte.json")
    @ResponseBody
    public BaseResponse infoDelete(@UserAgentRequest UserAgent userAgent, @RequestParam Integer id) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new BaseResponse(StatusResponse.LOGOUT);
        }
        ContractInfo info =contractInfoService.queryById(id);
        if (ObjectUtils.isEmpty(info)) {
            return new BaseResponse(StatusResponse.DELETE_FAIL, "合同不存在！");
        }
        if (contractInfoService.orderTotalById(id+"")>0) {
            return new BaseResponse(StatusResponse.DELETE_FAIL, "请先解绑该合同下已绑订单！");
        }
        try {
            if(contractInfoService.delete(id)){
                return new BaseResponse(StatusResponse.SUCCESS);
            }else{
                return new BaseResponse(StatusResponse.DELETE_FAIL);
            }
        }catch (Exception e){
            return new BaseResponse(StatusResponse.DELETE_FAIL);
        }
    }

    @DeleteMapping("/transaction/contract/file_delte.json")
    @ResponseBody
    public BaseResponse contractDelete(@UserAgentRequest UserAgent userAgent, @RequestParam Integer id,@RequestParam String name) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new BaseResponse(StatusResponse.LOGOUT);
        }
        ContractInfo info =contractInfoService.queryById(id);
        if (ObjectUtils.isEmpty(info)) {
            return new BaseResponse(StatusResponse.DELETE_FAIL, "合同不存在！");
        }
        try {
            String saveFolderPath = config.rootPath + config.contractPath+id+"/"+name;
            if(FileUtil.delFile(saveFolderPath)){
                return new BaseResponse(StatusResponse.SUCCESS);
            }else{
                return new BaseResponse(StatusResponse.DELETE_FAIL);
            }
        }catch (Exception e){
            return new BaseResponse(StatusResponse.DELETE_FAIL);
        }
    }

    @GetMapping("/transaction/contract/order_list.json")
    @ResponseBody
    public ModelResponse<List<ContractInfo>> orderList(@UserAgentRequest UserAgent userAgent, ContractInfo contractInfo) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new ModelResponse<>(StatusResponse.LOGOUT);
        }
        return new ModelResponse<>(StatusResponse.SUCCESS, contractInfoService.orderTotal(contractInfo), contractInfoService.orderList(contractInfo));
    }

    @GetMapping("/transaction/contract/bind_list.json")
    @ResponseBody
    public ModelResponse<List<ContractInfo>> bindList(@UserAgentRequest UserAgent userAgent, ContractInfo contractInfo) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new ModelResponse<>(StatusResponse.LOGOUT);
        }
        System.out.println(contractInfo.getContractId());
        return new ModelResponse<>(StatusResponse.SUCCESS, contractInfoService.orderTotalById(contractInfo.getContractId()), contractInfoService.orderListById(contractInfo));
    }

    @PostMapping("/transaction/contract/bind_order.json")
    @ResponseBody
    public BaseResponse orderBind(@UserAgentRequest UserAgent userAgent, ContractInfo contractInfo) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new ModelResponse<>(StatusResponse.LOGOUT);
        }
        //查订单是否被绑定过,且合同id不同,提示需要解绑,再绑定新
        ContractInfo bindInfo = contractInfoService.queryBindByOrder(contractInfo.getOrderId());
        if(bindInfo!=null){
            if(bindInfo.getContractId().equals(contractInfo.getContractId())){
                return new BaseResponse(StatusResponse.SUCCESS);
            }else{
                return new BaseResponse(StatusResponse.EXCEPTION, "订单已绑定其他合同，请先解绑后再重新绑定！");
            }
        }
        if(contractInfoService.bindSave(contractInfo)){
            return new BaseResponse(StatusResponse.SUCCESS);
        }else{
            return new BaseResponse(StatusResponse.SAVE_FAIL, "入库异常！");
        }
    }

    @PostMapping("/transaction/contract/delete_bind.json")
    @ResponseBody
    public BaseResponse deleteBind(@UserAgentRequest UserAgent userAgent, ContractInfo contractInfo) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new ModelResponse<>(StatusResponse.LOGOUT);
        }
        if(contractInfoService.deleteBind(contractInfo)){
            return new BaseResponse(StatusResponse.SUCCESS);
        }else{
            return new BaseResponse(StatusResponse.SAVE_FAIL, "入库异常！");
        }
    }
}
