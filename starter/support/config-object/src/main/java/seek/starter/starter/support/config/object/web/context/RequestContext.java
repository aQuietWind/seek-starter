package seek.starter.starter.support.config.object.web.context;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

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
}
