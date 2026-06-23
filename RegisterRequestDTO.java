package TaskManageMentTool_DB.DTO;

import com.TaskManageMentTool_DB.ENUM.Role;
import lombok.*;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class RegisterRequestDTO {
    public String userName;
    public String userOfficialEmail;
    public String password;
    public Role role;
}