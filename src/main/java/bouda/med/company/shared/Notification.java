package bouda.med.company.shared;


import java.util.Date;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Notification {
    private String content;
    private Date timestamp = new Date();


    public Notification(String content) {
        this.content = content;
    }
}