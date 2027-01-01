package seek.starter.starter.support.config.object.web.context;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import seek.starter.starter.support.config.object.common.common.object.exception.BizException;
import seek.starter.starter.support.config.object.common.common.object.exception.ErrorCodeEnum;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class RequestContext {
    private String traceId;
    private String tokenId;
    private String requestPath;
    private String ipAddress;
    private String roleName;
    private String token;
    private int tokenVersion=-1;
    private boolean ableSkip=false;

    public RequestContext(String traceId, String requestPath, String ipAddress, String token) {
        this.traceId = traceId;
        this.requestPath = requestPath;
        this.ipAddress = ipAddress;
        this.token = token;
    }
    public void checkRole(String roleName) {
        if (this.roleName.equals(roleName))return;
        throw new BizException(ErrorCodeEnum.PARAM_ERROR,"身份错误");
    }
    public Long getTokenIdByLong() {
        return Long.parseLong(tokenId);
    }
}
