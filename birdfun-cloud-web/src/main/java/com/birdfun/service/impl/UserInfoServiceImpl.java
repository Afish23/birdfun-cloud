package com.birdfun.service.impl;

import com.birdfun.component.RedisComponent;
import com.birdfun.entity.constants.Constants;
import com.birdfun.entity.dto.CountInfoDto;
import com.birdfun.entity.dto.SysSettingDto;
import com.birdfun.entity.dto.TokenUserInfoDto;
import com.birdfun.entity.dto.UserCountInfoDto;
import com.birdfun.entity.enums.PageSize;
import com.birdfun.entity.enums.ResponseCodeEnum;
import com.birdfun.entity.enums.UserSexEnum;
import com.birdfun.entity.enums.UserStatusEnum;
import com.birdfun.entity.po.UserFocus;
import com.birdfun.entity.po.UserInfo;
import com.birdfun.entity.query.SimplePage;
import com.birdfun.entity.query.UserFocusQuery;
import com.birdfun.entity.query.UserInfoQuery;
import com.birdfun.entity.vo.PaginationResultVO;
import com.birdfun.exception.BusinessException;
import com.birdfun.mappers.UserFocusMapper;
import com.birdfun.mappers.UserInfoMapper;
import com.birdfun.mappers.VideoInfoMapper;
import com.birdfun.service.UserInfoService;
import com.birdfun.utils.CopyTools;
import com.birdfun.utils.StringTools;
import io.seata.spring.annotation.GlobalTransactional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;


/**
 * 用户信息 业务接口实现
 */
@Service("userInfoService")
public class UserInfoServiceImpl implements UserInfoService {

	@Resource
	private UserInfoMapper<UserInfo, UserInfoQuery> userInfoMapper;

	@Resource
	private RedisComponent redisComponent;

    @Resource
    private UserFocusMapper<UserFocus, UserFocusQuery> userFocusMapper;
    @Resource
    private VideoInfoMapper videoInfoMapper;

	/**
	 * 根据条件查询列表
	 */
	@Override
	public List<UserInfo> findListByParam(UserInfoQuery param) {
		return this.userInfoMapper.selectList(param);
	}

	/**
	 * 根据条件查询列表
	 */
	@Override
	public Integer findCountByParam(UserInfoQuery param) {
		return this.userInfoMapper.selectCount(param);
	}

	/**
	 * 分页查询方法
	 */
	@Override
	public PaginationResultVO<UserInfo> findListByPage(UserInfoQuery param) {
		int count = this.findCountByParam(param);
		int pageSize = param.getPageSize() == null ? PageSize.SIZE15.getSize() : param.getPageSize();

		SimplePage page = new SimplePage(param.getPageNo(), count, pageSize);
		param.setSimplePage(page);
		List<UserInfo> list = this.findListByParam(param);
		PaginationResultVO<UserInfo> result = new PaginationResultVO(count, page.getPageSize(), page.getPageNo(), page.getPageTotal(), list);
		return result;
	}

	/**
	 * 新增
	 */
	@Override
	public Integer add(UserInfo bean) {
		return this.userInfoMapper.insert(bean);
	}

	/**
	 * 批量新增
	 */
	@Override
	public Integer addBatch(List<UserInfo> listBean) {
		if (listBean == null || listBean.isEmpty()) {
			return 0;
		}
		return this.userInfoMapper.insertBatch(listBean);
	}

	/**
	 * 批量新增或者修改
	 */
	@Override
	public Integer addOrUpdateBatch(List<UserInfo> listBean) {
		if (listBean == null || listBean.isEmpty()) {
			return 0;
		}
		return this.userInfoMapper.insertOrUpdateBatch(listBean);
	}

	/**
	 * 多条件更新
	 */
	@Override
	public Integer updateByParam(UserInfo bean, UserInfoQuery param) {
		StringTools.checkParam(param);
		return this.userInfoMapper.updateByParam(bean, param);
	}

	/**
	 * 多条件删除
	 */
	@Override
	public Integer deleteByParam(UserInfoQuery param) {
		StringTools.checkParam(param);
		return this.userInfoMapper.deleteByParam(param);
	}

	/**
	 * 根据UserId获取对象
	 */
	@Override
	public UserInfo getUserInfoByUserId(String userId) {
		return this.userInfoMapper.selectByUserId(userId);
	}

	/**
	 * 根据UserId修改
	 */
	@Override
	public Integer updateUserInfoByUserId(UserInfo bean, String userId) {
		return this.userInfoMapper.updateByUserId(bean, userId);
	}

	/**
	 * 根据UserId删除
	 */
	@Override
	public Integer deleteUserInfoByUserId(String userId) {
		return this.userInfoMapper.deleteByUserId(userId);
	}

	/**
	 * 根据Email获取对象
	 */
	@Override
	public UserInfo getUserInfoByEmail(String email) {
		return this.userInfoMapper.selectByEmail(email);
	}

	/**
	 * 根据Email修改
	 */
	@Override
	public Integer updateUserInfoByEmail(UserInfo bean, String email) {
		return this.userInfoMapper.updateByEmail(bean, email);
	}

	/**
	 * 根据Email删除
	 */
	@Override
	public Integer deleteUserInfoByEmail(String email) {
		return this.userInfoMapper.deleteByEmail(email);
	}

	/**
	 * 根据NickName获取对象
	 */
	@Override
	public UserInfo getUserInfoByNickName(String nickName) {
		return this.userInfoMapper.selectByNickName(nickName);
	}

	/**
	 * 根据NickName修改
	 */
	@Override
	public Integer updateUserInfoByNickName(UserInfo bean, String nickName) {
		return this.userInfoMapper.updateByNickName(bean, nickName);
	}

	/**
	 * 根据NickName删除
	 */
	@Override
	public Integer deleteUserInfoByNickName(String nickName) {
		return this.userInfoMapper.deleteByNickName(nickName);
	}

	@Override
	public void register(String email, String nickName, String registerPassword) {
		UserInfo userInfo = this.userInfoMapper.selectByEmail(email);
		if (userInfo != null) {
			throw new BusinessException("邮箱账号已经存在");
		}
		UserInfo nickNameUser = this.userInfoMapper.selectByNickName(nickName);
		if (nickNameUser != null) {
			throw new BusinessException("昵称已经存在");
		}
		userInfo = new UserInfo();
		String userId = StringTools.getRandomNumber(Constants.LENGTH_TEN);
		userInfo.setUserId(userId);
		userInfo.setNickName(nickName);
		userInfo.setEmail(email);
		userInfo.setPassword(StringTools.encodeByMd5(registerPassword));
		userInfo.setJoinTime(new Date());
		userInfo.setStatus(UserStatusEnum.ENABLE.getStatus());
		userInfo.setSex(UserSexEnum.SECRECY.getType());
		userInfo.setTheme(Constants.ONE);
		SysSettingDto sysSettingDto = redisComponent.getSysSettingDto();
		userInfo.setCurrentCoinCount(sysSettingDto.getRegisterCoinCount());
		userInfo.setTotalCoinCount(sysSettingDto.getRegisterCoinCount());
		this.userInfoMapper.insert(userInfo);
	}

	@Override
	public TokenUserInfoDto login(String email, String password, String ip) {
		UserInfo userInfo = this.userInfoMapper.selectByEmail(email);
		if (userInfo == null || !userInfo.getPassword().equals(password)) {
			throw new BusinessException("账号或者密码错误");
		}
		if (userInfo.getStatus().equals(UserStatusEnum.DISABLE.getStatus())) {
			throw new BusinessException("账号已禁用");
		}
		UserInfo updateInfo = new UserInfo();
		updateInfo.setLastLoginTime(new Date());
		updateInfo.setLastLoginIp(ip);
		this.userInfoMapper.updateByUserId(updateInfo, userInfo.getUserId());

		TokenUserInfoDto tokenUserInfoDto = CopyTools.copy(userInfo, TokenUserInfoDto.class);
		redisComponent.saveTokenInfo(tokenUserInfoDto);

		return tokenUserInfoDto;
	}

	@Override
	public UserInfo getUserDetailInfo(String currentUserId, String userId) {
		UserInfo userInfo = getUserInfoByUserId(userId);
		if (userInfo == null) {
			throw new BusinessException(ResponseCodeEnum.CODE_404);
		}
		CountInfoDto countInfoDto = videoInfoMapper.selectSumCountInfo(userId);
		CopyTools.copyProperties(countInfoDto, userInfo);
		Integer fansCount = userFocusMapper.selectFansCount(userId);
		Integer focusCount = userFocusMapper.selectFocusCount(userId);
		userInfo.setFansCount(fansCount);
		userInfo.setFocusCount(focusCount);
		if (currentUserId == null){
			userInfo.setHaveFocus(false);
		}else {
			UserFocus userFocus = userFocusMapper.selectByUserIdAndFocusUserId(userId, currentUserId);
			userInfo.setHaveFocus(userFocus != null);
		}
		return userInfo;
	}

	@Override
	@GlobalTransactional
	public void updateUserInfo(UserInfo userInfo, TokenUserInfoDto tokenUserInfoDto) {
		UserInfo dbInfo = this.userInfoMapper.selectByUserId(userInfo.getUserId());
		if (!dbInfo.getNickName().equals(userInfo.getNickName()) && dbInfo.getCurrentCoinCount() < Constants.UPDATE_NICK_NAME_COIN) {
			throw new BusinessException("硬币不足，无法修改昵称");
		}
		if (!dbInfo.getNickName().equals(userInfo.getNickName())) {
			Integer count = this.userInfoMapper.updateCoinCountInfo(userInfo.getUserId(), -Constants.UPDATE_NICK_NAME_COIN);
			if (count == 0) {
				throw new BusinessException("硬币不足，无法修改昵称");
			}
		}
		this.userInfoMapper.updateByUserId(userInfo, userInfo.getUserId());

		Boolean updateTokenInfo = false;
		if (!userInfo.getAvatar().equals(tokenUserInfoDto.getAvatar())) {
			tokenUserInfoDto.setAvatar(userInfo.getAvatar());
			updateTokenInfo = true;
		}
		if (!userInfo.getNickName().equals(tokenUserInfoDto.getNickName())) {
			tokenUserInfoDto.setNickName(userInfo.getNickName());
			updateTokenInfo = true;
		}
		if (updateTokenInfo) {
			redisComponent.updateTokenInfo(tokenUserInfoDto);
		}
	}

	@Override
	public UserCountInfoDto getUserCountInfo(String userId) {
		UserInfo userInfo = getUserInfoByUserId(userId);
		Integer fansCount = userFocusMapper.selectFansCount(userId);
		Integer focusCount = userFocusMapper.selectFocusCount(userId);
		UserCountInfoDto userCountInfoDto = new UserCountInfoDto();
		userCountInfoDto.setFansCount(fansCount);
		userCountInfoDto.setFocusCount(focusCount);
		userCountInfoDto.setCurrentCoinCount(userInfo.getCurrentCoinCount());
		return userCountInfoDto;
	}

	@Override
	public void changeUserStatus(String userId, Integer status) {
		UserInfo userInfo = new UserInfo();
		userInfo.setStatus(status);
		this.userInfoMapper.updateByUserId(userInfo, userId);
	}

	@Override
	public Integer updateCoinCountInfo(String userId, Integer changeCount) {
		return this.userInfoMapper.updateCoinCountInfo(userId, changeCount);
	}
}