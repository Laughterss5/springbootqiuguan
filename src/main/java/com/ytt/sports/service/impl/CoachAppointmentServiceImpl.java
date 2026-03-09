package com.ytt.sports.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ytt.sports.entity.CoachAppointment;
import com.ytt.sports.mapper.CoachAppointmentMapper;
import com.ytt.sports.service.CoachAppointmentService;
import org.springframework.stereotype.Service;

@Service
public class CoachAppointmentServiceImpl extends ServiceImpl<CoachAppointmentMapper, CoachAppointment> implements CoachAppointmentService {}
