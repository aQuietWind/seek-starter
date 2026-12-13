package seek.starter.starter.support.config.object.mq.rabbitmq;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class MessageData<T> {
    private String messageId;
    private T message;
    private DestinationData destination;
    private DestinationData delayDestination=null;
    private Integer delayLevel=null;
    private Integer redeliverCount=0;
    private Long version=null;
    private Long ttlMillis =null;
    private boolean completeDelay =true;
    private boolean needDelay=false;
    public MessageData(T message, DestinationData destination){
        this.message = message;
        this.destination = destination;
    }
    public MessageData(T message, DestinationData destination,long version){
        this.message = message;
        this.destination = destination;
        this.version=version;
    }
    public MessageData(T message,DestinationData destination,DestinationData delayDestination,int delayLevel){
        this.message = message;
        this.destination = destination;
        this.delayDestination=delayDestination;
        this.delayLevel=delayLevel;
        needDelay();
    }
    public MessageData(T message,DestinationData destination,DestinationData delayDestination,int delayLevel,Long version){
        this.message = message;
        this.destination = destination;
        this.delayDestination=delayDestination;
        this.delayLevel=delayLevel;
        this.version=version;
        needDelay();
    }

    public boolean validVersion(long otherVersion){
        if (version==null)return false;
        return version>otherVersion;
    }
    public void ackCompleteDelay(){
        completeDelay =true;
    }
    public void needDelay(){
        completeDelay =false;
        needDelay=true;
    }
    public void delay(DestinationData delayDestination,int delayLevel){
        this.delayDestination=delayDestination;
        this.delayLevel=delayLevel;
        needDelay();
    }


}
