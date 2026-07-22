package com.ifacebox.web.modules.resource.progress.controller;

import com.ifacebox.web.common.annotation.UserAgentRequest;
import com.ifacebox.web.common.model.ModelResponse;
import com.ifacebox.web.common.model.StatusResponse;
import com.ifacebox.web.common.model.UserAgent;
import com.ifacebox.web.modules.resource.industry.model.IndustryInfo;
import com.ifacebox.web.modules.resource.media.model.MediaInfo;
import com.ifacebox.web.modules.resource.progress.model.Progress;
import com.ifacebox.web.modules.resource.progress.service.ProgressService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.List;
@Controller
public class ProgressController {

    @Resource
    public ProgressService progressService;

    @GetMapping("/speed/progress/info.json")
    @ResponseBody
    public ModelResponse<Progress> progress(@UserAgentRequest UserAgent userAgent,HttpServletRequest request) {
        String jobId = request.getParameter("jobId");
        return new ModelResponse<>(StatusResponse.SUCCESS, progressService.findById(jobId));
    }

}
