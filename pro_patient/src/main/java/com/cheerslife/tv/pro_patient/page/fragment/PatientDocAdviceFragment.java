package com.cheerslife.tv.pro_patient.page.fragment;

import android.arch.lifecycle.ViewModelProviders;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;

import com.cheerslife.interfaces.Callback;
import com.cheerslife.lib_common.application.BaseFragment;
import com.cheerslife.lib_common.view.CircleTextView;
import com.cheerslife.plat.pojos.own.patient.P_Advice;
import com.cheerslife.plat.pojos.own.patient.P_Patient;
import com.cheerslife.tv.pro_patient.R;
import com.cheerslife.tv.pro_patient.R2;
import com.cheerslife.tv.pro_patient.viewmodel.PatientViewModel;
import com.cheerslife.utils.api.TimeUtils;
import com.google.common.collect.Lists;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

import butterknife.BindView;
import butterknife.ButterKnife;

/**
 * Author:rent
 * date:2018/12/14
 * des:
 */
public class PatientDocAdviceFragment extends BaseFragment {
    private int UUID;
    private String InHosID;//
    private int InHosTimes;//

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        PatientViewModel viewModel = ViewModelProviders.of(getActivity()).get(PatientViewModel.class);
        viewModel.getDetaildLiveData(UUID).removeObservers(this);
    }

    @Override
    protected void initWidget() {
        if (!mRootView.isInEditMode()) {
            mBinder = ButterKnife.bind(PatientDocAdviceFragment.this, mRootView);
        }
        Bundle bundle = getArguments();
        UUID = bundle.getInt("UUID");

        PatientViewModel viewModel = ViewModelProviders.of(getActivity()).get(PatientViewModel.class);
        viewModel.getDetaildLiveData(UUID).observe(this, patientDetail -> {
            P_Patient patient = patientDetail.patient;
            InHosID = patient.getInHosID();
            InHosTimes = patient.getInHosTimes();
            viewModel.getDocAdvice(InHosID, InHosTimes, "长期医嘱", new Callback<List<P_Advice>>() {
                @Override
                public void onSuccess(List<P_Advice> p_advices) {
                    longAdvices.clear();
                    longAdvices.addAll(p_advices);
                    filterList.clear();
                    filterList.addAll(longAdvices);
                    update(mIndex);
                }

                @Override
                public void onFailure(Throwable t) {

                }
            });

            viewModel.getDocAdvice(InHosID, InHosTimes, "临时医嘱", new Callback<List<P_Advice>>() {
                @Override
                public void onSuccess(List<P_Advice> p_advices) {
                    shortAdvices.clear();
                    shortAdvices.addAll(p_advices);
                    filterList.clear();
                    filterList.addAll(shortAdvices);
                    update(mIndex);
                }

                @Override
                public void onFailure(Throwable t) {

                }
            });

        });

        updateClickListeren();
    }


    @Override
    protected int getLayoutId() {
        return R.layout.pat_patient_detail_docadvice;
    }


    private List<P_Advice> longAdvices = Lists.newLinkedList();
    private List<P_Advice> shortAdvices = Lists.newLinkedList();


    @BindView(R2.id.detail_docadvice_listview)
    ListView detail_docadvice_listview;
    BaseAdapter adapter;
    private List<P_Advice> filterList = Lists.newLinkedList();

    private void updateListView() {
        if (adapter == null && detail_docadvice_listview.getAdapter() == null) {
            adapter = new BaseAdapter() {
                @Override
                public int getCount() {
                    if (filterList == null)
                        return 0;
                    return filterList.size();
                }

                @Override
                public Object getItem(int position) {
                    return null;
                }

                @Override
                public long getItemId(int position) {
                    return position;
                }

                @Override
                public View getView(int position, View convertView, ViewGroup parent) {
                    ViewHolder viewHolder;
                    if (convertView != null) {
                        viewHolder = (ViewHolder) convertView.getTag();
                    } else {
                        convertView = mInflater.inflate(R.layout.pat_patient_detail_docadvice_item, parent, false);
                        viewHolder = new ViewHolder(convertView);
                        convertView.setTag(viewHolder);
                    }
                    setValue(viewHolder, filterList.get(position));
                    if (position % 2 == 0)
                        convertView.setBackgroundColor(Color.parseColor("#EDEFF7"));
                    else
                        convertView.setBackgroundColor(Color.parseColor("#F8F8F8"));
                    return convertView;
                }

                private void setValue(ViewHolder vh, P_Advice ad) {
                    short status = ad.getDoctorAdviceStatus();
                    switch (status) {
                        case 3:
                            vh.status.setText("停");
                            vh.status.setVisibility(View.VISIBLE);
                            vh.status.setBackgroundColor(getResources().getColor(R.color.libui_105, null));
                            break;
                        case 4:
                            vh.status.setText("废");
                            vh.status.setVisibility(View.VISIBLE);
                            vh.status.setBackgroundColor(getResources().getColor(R.color.libui_104, null));
                            break;
                        default:
                            vh.status.setVisibility(View.INVISIBLE);
                            break;
                    }
                    if (ad.getStartDateTime() != null)
                        vh.starttime.setText(TimeUtils.SDF_DEFAULT.format(ad.getStartDateTime()));
                    vh.classes.setText(ad.getDoctorAdviceType());
                    vh.content.setText(ad.getDoctorAdviceContent());
                    vh.medtype.setText(ad.getMedicationMethod());
                    vh.fre.setText(ad.getFrequency());
                    vh.onemeasure.setText(ad.getDosage() + ad.getDosageUnit());
                    vh.zhutuo.setText(ad.getNote());
                }

                class ViewHolder {
                    TextView status, starttime, classes, content, medtype, fre, onemeasure, zhutuo, isexc, excman, exctime, excstanded;

                    ViewHolder(View layout) {
                        status = layout.findViewById(R.id.docadvice_circle);
                        starttime = layout.findViewById(R.id.docadvice_circle_starttime);
                        classes = layout.findViewById(R.id.docadvice_circle_class);
                        content = layout.findViewById(R.id.docadvice_circle_content);
                        medtype = layout.findViewById(R.id.docadvice_circle_medtype);
                        fre = layout.findViewById(R.id.docadvice_circle_fre);
                        onemeasure = layout.findViewById(R.id.docadvice_circle_onemeasure);
                        zhutuo = layout.findViewById(R.id.docadvice_circle_zhutuo);
                        isexc = layout.findViewById(R.id.docadvice_circle_isexc);
                        excman = layout.findViewById(R.id.docadvice_circle_excman);
                        exctime = layout.findViewById(R.id.docadvice_circle_exctime);
                        excstanded = layout.findViewById(R.id.docadvice_circle_excstand);
                    }
                }
            };
            detail_docadvice_listview.setAdapter(adapter);
        } else {
            filterList.sort((o1, o2) -> {
                if (o1.getStartDateTime().getTime() > o2.getStartDateTime().getTime()) {
                    return -1;
                } else
                    return 1;
            });
            adapter.notifyDataSetChanged();
        }

    }


    @BindView(R2.id.docadvice_long)
    View docadvice_long;
    @BindView(R2.id.docadvice_short)
    View docadvice_short;
    @BindView(R2.id.docadvice_all)
    TextView docadvice_all;
    @BindView(R2.id.docadvice_stop)
    TextView docadvice_stop;
    @BindView(R2.id.docadvice_cancel)
    TextView docadvice_cancel;
    short mIndex = 0;

    private void update(short index) {
        if (index == 0) {
            filterList.clear();
            filterList.addAll(longAdvices);
        } else if (index == 1) {
            filterList.clear();
            filterList.addAll(shortAdvices);
        } else if (index == 2) {
            filterList.clear();
            if (docadvice_long.getTag() != null)
                filterList.addAll(longAdvices);
            else
                filterList.addAll(shortAdvices);
        } else if (index == 3) {
            filterList.clear();
            if (docadvice_long.getTag() != null) {
                filterList = longAdvices.stream().filter(p_advice -> p_advice.getDoctorAdviceStatus() == 3).collect(Collectors.toList());
            } else {
                filterList = shortAdvices.stream().filter(p_advice -> p_advice.getDoctorAdviceStatus() == 3).collect(Collectors.toList());
            }
        } else if (index == 4) {
            filterList.clear();
            if (docadvice_long.getTag() != null) {
                filterList = longAdvices.stream().filter(p_advice -> p_advice.getDoctorAdviceStatus() == 4).collect(Collectors.toList());
            } else {
                filterList = shortAdvices.stream().filter(p_advice -> p_advice.getDoctorAdviceStatus() == 4).collect(Collectors.toList());
            }
        }
        updateListView();
    }

    private View.OnClickListener clickListener = v -> {

        if (v.getId() == R.id.docadvice_long) {
            if (docadvice_long.getTag() == null) {
                docadvice_short.setTag(null);
                docadvice_short.setBackground(getResources().getDrawable(R.drawable.pat_patientdetail_bottwo, null));
                docadvice_long.setTag(0);
                docadvice_long.setBackground(getResources().getDrawable(R.drawable.pat_patientdetail_botone, null));

                if (docadvice_all.getTag() == null) {
                    docadvice_all.setTextColor(getResources().getColor(R.color.libui_102, null));
                    docadvice_stop.setTextColor(getResources().getColor(R.color.libui_text003, null));
                    docadvice_cancel.setTextColor(getResources().getColor(R.color.libui_text003, null));
                    docadvice_all.setTag(new Object());
                    docadvice_stop.setTag(null);
                    docadvice_cancel.setTag(null);
                }
                mIndex = 0;
                update(mIndex);
            }
        } else if (v.getId() == R.id.docadvice_short) {
            if (docadvice_short.getTag() == null) {
                docadvice_long.setTag(null);
                docadvice_long.setBackground(getResources().getDrawable(R.drawable.pat_patientdetail_bottwo, null));
                docadvice_short.setTag(0);
                docadvice_short.setBackground(getResources().getDrawable(R.drawable.pat_patientdetail_botone, null));

                if (docadvice_all.getTag() == null) {
                    docadvice_all.setTextColor(getResources().getColor(R.color.libui_102, null));
                    docadvice_stop.setTextColor(getResources().getColor(R.color.libui_text003, null));
                    docadvice_cancel.setTextColor(getResources().getColor(R.color.libui_text003, null));
                    docadvice_all.setTag(new Object());
                    docadvice_stop.setTag(null);
                    docadvice_cancel.setTag(null);
                }
                mIndex = 1;
                update(mIndex);

            }
        } else if (v.getId() == R.id.docadvice_all) {
            if (docadvice_all.getTag() == null) {
                docadvice_all.setTextColor(getResources().getColor(R.color.libui_102, null));
                docadvice_stop.setTextColor(getResources().getColor(R.color.libui_text003, null));
                docadvice_cancel.setTextColor(getResources().getColor(R.color.libui_text003, null));
                docadvice_all.setTag(new Object());
                docadvice_stop.setTag(null);
                docadvice_cancel.setTag(null);
                mIndex = 2;
                update(mIndex);
            }

        } else if (v.getId() == R.id.docadvice_stop) {
            if (docadvice_stop.getTag() == null) {
                docadvice_all.setTextColor(getResources().getColor(R.color.libui_text003, null));
                docadvice_stop.setTextColor(getResources().getColor(R.color.libui_102, null));
                docadvice_cancel.setTextColor(getResources().getColor(R.color.libui_text003, null));
                docadvice_stop.setTag(new Object());
                docadvice_all.setTag(null);
                docadvice_cancel.setTag(null);
                mIndex = 3;
                update(mIndex);
            }
        } else if (v.getId() == R.id.docadvice_cancel) {
            if (docadvice_cancel.getTag() == null) {
                docadvice_all.setTextColor(getResources().getColor(R.color.libui_text003, null));
                docadvice_stop.setTextColor(getResources().getColor(R.color.libui_text003, null));
                docadvice_cancel.setTextColor(getResources().getColor(R.color.libui_102, null));
                docadvice_cancel.setTag(new Object());
                docadvice_stop.setTag(null);
                docadvice_all.setTag(null);
                mIndex = 4;
                update(mIndex);
            }
        }
    };

    private void updateClickListeren() {
        docadvice_long.setOnClickListener(clickListener);
        docadvice_short.setOnClickListener(clickListener);
        docadvice_all.setOnClickListener(clickListener);
        docadvice_stop.setOnClickListener(clickListener);
        docadvice_cancel.setOnClickListener(clickListener);
    }
}
