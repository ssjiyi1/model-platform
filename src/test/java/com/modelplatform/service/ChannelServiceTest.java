package com.modelplatform.service;

import com.modelplatform.dto.ChannelDTO;
import com.modelplatform.entity.Channel;
import com.modelplatform.enums.ChannelStatus;
import com.modelplatform.enums.ModelType;
import com.modelplatform.enums.Provider;
import com.modelplatform.repository.ChannelRepository;
import com.modelplatform.service.impl.ChannelServiceImpl;
import com.modelplatform.util.EncryptUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * ChannelService单元测试
 */
@ExtendWith(MockitoExtension.class)
class ChannelServiceTest {

    @Mock
    private ChannelRepository channelRepository;

    @Mock
    private EncryptUtil encryptUtil;

    @InjectMocks
    private ChannelServiceImpl channelService;

    private Channel testChannel;

    @BeforeEach
    void setUp() {
        testChannel = new Channel();
        testChannel.setId(1L);
        testChannel.setName("测试渠道");
        testChannel.setProvider(Provider.ALIBABA);
        testChannel.setModelType(ModelType.TEXT_CHAT);
        testChannel.setModelName("qwen-turbo");
        testChannel.setApiKey("encrypted-key");
        testChannel.setStatus(ChannelStatus.ACTIVE);
    }

    @Test
    void testGetChannelList() {
        Pageable pageable = PageRequest.of(0, 10);
        List<Channel> channels = Arrays.asList(testChannel);
        Page<Channel> channelPage = new PageImpl<>(channels);

        when(channelRepository.findByFilters(any(), any(), any(), any(Pageable.class)))
                .thenReturn(channelPage);
        when(encryptUtil.decrypt(any())).thenReturn("test-api-key");
        when(encryptUtil.maskApiKey(any())).thenReturn("test****key");

        Page<ChannelDTO.ListResponse> result = channelService.getChannelList(
                null, null, null, pageable);

        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertEquals("测试渠道", result.getContent().get(0).getName());
        verify(channelRepository).findByFilters(null, null, null, pageable);
    }

    @Test
    void testGetChannelDetail() {
        when(channelRepository.findById(1L)).thenReturn(Optional.of(testChannel));
        when(encryptUtil.decrypt(any())).thenReturn("test-api-key");
        when(encryptUtil.maskApiKey(any())).thenReturn("test****key");

        ChannelDTO.DetailResponse result = channelService.getChannelDetail(1L);

        assertNotNull(result);
        assertEquals("测试渠道", result.getName());
        assertEquals(Provider.ALIBABA, result.getProvider());
    }

    @Test
    void testCreateChannel() {
        ChannelDTO.CreateRequest request = new ChannelDTO.CreateRequest();
        request.setName("新渠道");
        request.setProvider(Provider.BAIDU);
        request.setModelType(ModelType.TEXT_CHAT);
        request.setModelName("ernie-4.0");
        request.setApiKey("test-api-key");

        when(channelRepository.existsByName("新渠道")).thenReturn(false);
        when(encryptUtil.encrypt("test-api-key")).thenReturn("encrypted-key");
        when(channelRepository.save(any(Channel.class))).thenAnswer(invocation -> {
            Channel saved = invocation.getArgument(0);
            saved.setId(2L);
            return saved;
        });

        ChannelDTO.DetailResponse result = channelService.createChannel(request);

        assertNotNull(result);
        verify(channelRepository).save(any(Channel.class));
    }

    @Test
    void testDeleteChannel() {
        when(channelRepository.findById(1L)).thenReturn(Optional.of(testChannel));
        doNothing().when(channelRepository).delete(any(Channel.class));

        channelService.deleteChannel(1L);

        verify(channelRepository).delete(testChannel);
    }

    @Test
    void testToggleStatus() {
        when(channelRepository.findById(1L)).thenReturn(Optional.of(testChannel));
        when(channelRepository.save(any(Channel.class))).thenReturn(testChannel);

        ChannelDTO.DetailResponse result = channelService.toggleStatus(1L);

        assertNotNull(result);
        verify(channelRepository).save(any(Channel.class));
    }

    @Test
    void testGetAvailableChannels() {
        List<Channel> channels = Arrays.asList(testChannel);
        when(channelRepository.findByModelTypeAndStatus(ModelType.TEXT_CHAT, ChannelStatus.ACTIVE))
                .thenReturn(channels);

        List<ChannelDTO.Option> result = channelService.getAvailableChannels(ModelType.TEXT_CHAT);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("测试渠道", result.get(0).getName());
    }
}