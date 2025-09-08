package vn.gov.moit.util;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;
import vn.gov.moit.domain.QuantityUnit;
import vn.gov.moit.domain.StepStatus;
import vn.gov.moit.domain.User;
import vn.gov.moit.repository.QuantityUnitRepository;
import vn.gov.moit.repository.StepStatusRepository;
import vn.gov.moit.repository.UserRepository;
import vn.gov.moit.service.dto.custom.response.auth.UserBytResponse;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)

@Component
public class CacheUtil {

    CacheManager cacheManager;
    UserRepository userRepository;
    StepStatusRepository stepStatusRepository;
    QuantityUnitRepository quantityUnitRepository;

    // cache thông tin user;
    private final String All_User_Key = "All_User";
    public Map<UUID, User> getMapAllUsers(){
        Cache cache = cacheManager.getCache(this.getClass().getName());
        if(cache != null){
            Cache.ValueWrapper valueWrapper = cache.get(All_User_Key);
            if(valueWrapper != null){
                return  (Map<UUID, User>) valueWrapper.get();
            }
        }
        Map<UUID, User> result = this.userRepository.findAll().stream().collect(Collectors.toMap(ele -> ele.getId(), ele -> ele));
        if(cache != null){
            cache.put(All_User_Key, result);
        }
        return result;
    }

    // cache danh mục trạng thái bước quy trình
    private final String All_StepStatus_Key = "All_StepStatus";
    public List<StepStatus> getAllStepStatus(){
        Cache cache = cacheManager.getCache(this.getClass().getName());
        if(cache != null){
            Cache.ValueWrapper valueWrapper = cache.get(All_StepStatus_Key);
            if(valueWrapper != null){
                return  (List<StepStatus>) valueWrapper.get();
            }
        }
        List<StepStatus> stepStatusList = this.stepStatusRepository.findAll();
        if(cache != null){
            cache.put(All_StepStatus_Key, stepStatusList);
        }
        return stepStatusList;
    }

    // cache danh mục đơn vị tính số lượng tiền chất
    private final String All_Quantity_Unit = "All_QuantityUnit";
    public List<QuantityUnit> getAllQuantityUnit(){
        Cache cache = cacheManager.getCache(this.getClass().getName());
        if(cache != null){
            Cache.ValueWrapper valueWrapper = cache.get(All_Quantity_Unit);
            if(valueWrapper != null){
                return  (List<QuantityUnit>) valueWrapper.get();
            }
        }
        List<QuantityUnit> quantityUnitList = this.quantityUnitRepository.findAll();
        if(cache != null){
            cache.put(All_Quantity_Unit, quantityUnitList);
        }
        return quantityUnitList;
    }

    // cached danh sách token và User tương ứng
    private final String MAP_Token_UserDetail = "MAP_Token_UserDetail";
    public Map<String, UserDetails> getMapTokenUserDetail(){
        Cache cache = cacheManager.getCache(this.getClass().getName());
        if(cache != null){
            Cache.ValueWrapper valueWrapper = cache.get(this.MAP_Token_UserDetail);
            if(valueWrapper != null){
                return  (Map<String, UserDetails>) valueWrapper.get();
            }
        }
        Map<String, UserDetails> mapTokenUserDetail = new HashMap<>();
        if(cache != null){
            cache.put(this.MAP_Token_UserDetail, mapTokenUserDetail);
        }
        return mapTokenUserDetail;
    }

    // ham update cached cho MAP_Token_UserDetail
    public void updateMapTokenUserDetail(String token, UserDetails userDetails){
        try {
            Cache cache = cacheManager.getCache(this.getClass().getName());
            if(cache != null){
                Cache.ValueWrapper valueWrapper = cache.get(this.MAP_Token_UserDetail);
                if(valueWrapper != null){
                    Map<String, UserDetails> mapTokenUserDetail = (Map<String, UserDetails>) valueWrapper.get();
                    if(mapTokenUserDetail != null){
                        mapTokenUserDetail.put(token, userDetails);
                        cache.put(this.MAP_Token_UserDetail, mapTokenUserDetail);
                    }
                }
            }
        }catch (Exception ex){
        }
    }

    // cache thông tin user;
    private final String All_User_Eid_Key = "All_User_Eid";

    public Map<String, UserBytResponse> getMapAllEidUsers(String tokenExpired) {
        Cache cache = cacheManager.getCache(this.getClass().getName());
        if (cache != null) {
            Cache.ValueWrapper valueWrapper = cache.get(this.All_User_Eid_Key);
            if (valueWrapper != null) {
                return (Map<String, UserBytResponse>) valueWrapper.get();
            }
        }
        Map<String, UserBytResponse> mapTokenUser = new HashMap<>();
        if (cache != null) {
            cache.put(this.All_User_Eid_Key, mapTokenUser);
        }
        return mapTokenUser;
    }


}
