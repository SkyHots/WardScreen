package com.cheerslife.tv.pro_nursing.page;

import android.arch.lifecycle.ViewModelProviders;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Outline;
import android.graphics.Rect;
import android.support.annotation.NonNull;
import android.support.v4.view.PagerAdapter;
import android.support.v7.widget.GridLayoutManager;
import android.support.v7.widget.RecyclerView;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.widget.AdapterView;
import android.widget.BaseAdapter;
import android.widget.EditText;
import android.widget.GridLayout;
import android.widget.GridView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.RelativeLayout;
import android.widget.TextView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.resource.bitmap.RoundedCorners;
import com.bumptech.glide.request.RequestOptions;
import com.cheerslife.LogLevel;
import com.cheerslife.interfaces.Callback;
import com.cheerslife.lib_common.application.HeadPage;
import com.cheerslife.lib_common.io.clouds.HttpRestCloudService;
import com.cheerslife.lib_common.io.clouds.pojos.RCRequest;
import com.cheerslife.lib_common.utils.P_BedSort;
import com.cheerslife.lib_common.view.CircleTextView;
import com.cheerslife.lib_common.view.DropEditText;
import com.cheerslife.lib_common.view.MenuTabLayout;
import com.cheerslife.plat.Plat;
import com.cheerslife.plat.pojos.own.nurse.P_NurseItem;
import com.cheerslife.plat.pojos.own.other.P_DoctorDuty;
import com.cheerslife.plat.pojos.own.other.P_Note;
import com.cheerslife.plat.pojos.own.other.P_Receipt;
import com.cheerslife.plat.pojos.own.other.P_TelPhone;
import com.cheerslife.plat.pojos.own.patient.P_Patient;
import com.cheerslife.plat.pojos.own.place.P_Bed;
import com.cheerslife.tv.pro_nursing.R;
import com.cheerslife.tv.pro_nursing.R2;
import com.cheerslife.tv.pro_nursing.pojos.own.BedPatient;
import com.cheerslife.tv.pro_nursing.pojos.own.ExchangeBed;
import com.cheerslife.tv.pro_nursing.pojos.own.NurseItem;
import com.cheerslife.tv.pro_nursing.view.MainPopueWindow;
import com.cheerslife.tv.pro_nursing.view.NurseItemTextView;
import com.cheerslife.tv.pro_nursing.view.NurseMainDataView;
import com.cheerslife.tv.pro_nursing.view.NurseMenuCustomLinear;
import com.cheerslife.tv.pro_nursing.view.NurseUnMainRecycleView;
import com.cheerslife.tv.pro_nursing.viewmodel.NurseItemViewModel;
import com.cheerslife.ui.view.HelperView_UI;
import com.cheerslife.ui.view.IconTextView;
import com.cheerslife.utils.ButtonUtils;
import com.cheerslife.utils.StringUtils;
import com.cheerslife.utils.VLog;
import com.cheerslife.utils.api.DisplayUtils;
import com.cheerslife.utils.api.TimeUtils;
import com.cheerslife.utils.api.ToastUtils;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

import org.w3c.dom.Text;

import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedList;
import java.util.List;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

import butterknife.BindView;
import butterknife.ButterKnife;
import io.realm.RealmObject;

/**
 * Author:rent
 * date:2018/10/31
 * des:
 */
public class NursePage extends HeadPage {
    @BindView(R2.id.fragment_home_recyc)
    RecyclerView fragment_home_recyc;

    @Override
    public void onPageInActivated() {
        if (LogLevel.LOG3) {
            VLog.i("20181112", this + " onPageInActivated ");
        }
    }

    @Override
    public void onPageActivated() {
        if (LogLevel.LOG3) {
            VLog.i("20181112", this + " onPageActivated ");
        }
    }


    @Override
    protected int getLayoutId() {
        return R.layout.nurse_fragment_home_;
    }

    @Override
    protected void initWidget() {
        if (!mRootView.isInEditMode()) {
            mBinder = ButterKnife.bind(NursePage.this, mRootView);
        }
        initViewModel();
        initDefaultwidget();
        updateRecycle();
        updateFirstData();
        updateDutyDoc();
        updateChangeBed();
        updateNote();

    }

    NurseItemViewModel nurseItemViewModel;

    private void initViewModel() {
        nurseItemViewModel = ViewModelProviders.of(getActivity()).get(NurseItemViewModel.class);
        nurseItemViewModel.getMainLiveData().observe(this, nurseItem -> {
            for (Set<NurseItem.NurseItemInterface> list : nurseItem.important_data.values()) {
                for (NurseItem.NurseItemInterface item : list) {
                    P_BedSort.sortByPBed(item.getPatients());
                }
            }
            important.clear();
            important.putAll(nurseItem.important_data);
            umImportantContents.clear();
            for (NurseItem.NurseItemInterface item : nurseItem.unimportant_data) {
                P_BedSort.sortByPBed(item.getPatients());
            }
            umImportantContents.addAll(NurseItem.sortUnImportantData(nurseItem.unimportant_data));
            updateFirstData();
            updateRecycle();
        });
        nurseItemViewModel.dutyDoctor.observe(this, p_doctorDuties -> {
            mDutyDoc.clear();
            if (p_doctorDuties != null)
                mDutyDoc.addAll(Plat.getRealm().copyFromRealm(p_doctorDuties));
            updateDutyDoc();
        });

        nurseItemViewModel.changeBed.observe(this, bedList -> {
            mBed.clear();
            for (ExchangeBed bed : bedList) {
                if (bed.bedExchange != null)
                    bed.bedExchange = Plat.getRealm().copyFromRealm(bed.bedExchange);
                if (bed.oldBed != null)
                    bed.oldBed = Plat.getRealm().copyFromRealm(bed.oldBed);
                if (bed.newBed != null)
                    bed.newBed = Plat.getRealm().copyFromRealm(bed.newBed);
            }
            mBed.addAll(bedList);
            updateChangeBed();
        });

        nurseItemViewModel.noteLiveData.observe(this, p_notes -> {
            mNote.clear();
            mNote.addAll(Plat.getRealm().copyFromRealm(p_notes));
            updateNote();
        });

        nurseItemViewModel.receiptLiveData.observe(this, p_receipts -> {
            mReceipt.clear();
            mReceipt.addAll(Plat.getRealm().copyFromRealm(p_receipts));
            updateReceipt();
        });

        nurseItemViewModel.telphoneLiveData.observe(this, telPhones -> {
            mTelPhone.clear();
            mTelPhone.addAll(Plat.getRealm().copyFromRealm(telPhones));
            updateTelAdapter();
        });

    }


    /**
     * 值班医生
     */
    private List<P_DoctorDuty> mDutyDoc = new ArrayList<>();
    private BaseAdapter docBaseAdapter;

    private void updateDutyDoc() {
        NurseMenuCustomLinear nurseMenuCustomLinear = mRootView.findViewById(R.id.fragment_home_doc);
        ListView listView = nurseMenuCustomLinear.findViewById(R.id.menu_content_listview);
        if (docBaseAdapter == null || listView.getAdapter() == null) {
//            nurseMenuCustomLinear.setEditView();
            docBaseAdapter = new BaseAdapter() {
                @Override
                public int getCount() {
                    if (mDutyDoc.size() > 0) {
                        if (RealmObject.isValid(mDutyDoc.get(0)) == false)
                            return 0;
                    }
                    return mDutyDoc.size();
                }

                @Override
                public Object getItem(int position) {
                    return mDutyDoc.get(position);
                }

                @Override
                public long getItemId(int position) {
                    return position;
                }

                class ViewHolder {
                    TextView item_doc_name, item_doc_phone;
                    ImageView item_doc_img;

                    public ViewHolder(TextView item_doc_name, TextView item_doc_phone, ImageView item_doc_img) {
                        this.item_doc_name = item_doc_name;
                        this.item_doc_phone = item_doc_phone;
                        this.item_doc_img = item_doc_img;
                    }
                }

                @Override
                public View getView(int position, View convertView, ViewGroup parent) {
                    ViewHolder viewHolder;
                    if (convertView == null) {
                        convertView = LayoutInflater.from(getContext()).inflate(R.layout.nurse_home_menu_item_doc, parent, false);
                        viewHolder = new ViewHolder(convertView.findViewById(R.id.item_doc_name), convertView.findViewById(R.id.item_doc_phone)
                                , convertView.findViewById(R.id.item_doc_img));
                        convertView.setTag(viewHolder);
                    } else {
                        viewHolder = (ViewHolder) convertView.getTag();
                    }


                    viewHolder.item_doc_name.setText(mDutyDoc.get(position).getName());
                    viewHolder.item_doc_phone.setText(mDutyDoc.get(position).getPhone());
                    RoundedCorners roundedCorners = new RoundedCorners(DisplayUtils.dip2px(getActivity(), 12));
                    ImageView img = viewHolder.item_doc_img;
                    LinearLayout.LayoutParams params = (LinearLayout.LayoutParams) img.getLayoutParams();
                    RequestOptions options = RequestOptions.bitmapTransform(roundedCorners).override(DisplayUtils.dip2px(getActivity(), params.width),
                            DisplayUtils.dip2px(getActivity(), params.height));
                    options.error(R.mipmap.lib_com_man_default);
                    Glide.with(getActivity()).load(mDutyDoc.get(position).getWorkPhoto()).apply(options).into(img);
                    return convertView;
                }
            };

            listView.setAdapter(docBaseAdapter);
        } else {
            docBaseAdapter.notifyDataSetChanged();
        }
    }

    /**
     * 换床
     */
    private List<ExchangeBed> mBed = new ArrayList<>();
    private BaseAdapter bedBaseAdapter;
    private short[] optBed = new short[]{0};
    ListView bedList;
    ExchangeBed TranID;
    String OldChengeBed;
    String NewChengeBed;
    public TextWatcher changeOld = new TextWatcher() {
        @Override
        public void beforeTextChanged(CharSequence s, int start, int count, int after) {

        }

        @Override
        public void onTextChanged(CharSequence s, int start, int before, int count) {
            if (s != null)
                OldChengeBed = s.toString();
            else
                OldChengeBed = "";
        }

        @Override
        public void afterTextChanged(Editable s) {

        }
    };
    public TextWatcher chengeNew = new TextWatcher() {
        @Override
        public void beforeTextChanged(CharSequence s, int start, int count, int after) {

        }

        @Override
        public void onTextChanged(CharSequence s, int start, int before, int count) {
            if (s != null)
                NewChengeBed = s.toString();
            else
                NewChengeBed = "";
        }

        @Override
        public void afterTextChanged(Editable s) {

        }
    };

    private void updateChangeBed() {
        NurseMenuCustomLinear<ExchangeBed> nurseMenuCustomLinear = mRootView.findViewById(R.id.fragment_home_bed);
        bedList = nurseMenuCustomLinear.findViewById(R.id.menu_content_listview);
        if (bedBaseAdapter == null || bedList.getAdapter() == null) {
            bedList.setChoiceMode(ListView.CHOICE_MODE_SINGLE);
            bedList.setOnItemClickListener((parent, view, position, id) -> {
                if (optBed[0] == 2) {
                    TranID = mBed.get(position);
                    bedBaseAdapter.notifyDataSetChanged();
                }
            });
            bedBaseAdapter = new BaseAdapter() {

                @Override
                public int getCount() {
                    if (optBed[0] == 1) {
                        return mBed.size() + 1;
                    }
                    return mBed.size();
                }

                @Override
                public Object getItem(int position) {
                    return mBed.get(position);
                }

                @Override
                public long getItemId(int position) {
                    return position;
                }

                class ViewHolder {
                    TextView oldBed;
                    TextView newBed;
                    DropEditText oldBedEdt;
                    DropEditText newBedEdt;
                    IconTextView bedPigeon;

                    public ViewHolder(TextView oldBed, TextView newBed, DropEditText oldBedEdt, DropEditText newBedEdt, IconTextView bedPigeon) {
                        this.oldBed = oldBed;
                        this.newBed = newBed;
                        this.oldBedEdt = oldBedEdt;
                        this.newBedEdt = newBedEdt;
                        this.bedPigeon = bedPigeon;
                    }
                }

                @Override
                public View getView(int position, View convertView, ViewGroup parent) {
                    ViewHolder viewHolder;
                    LinearLayout layout;
                    if (convertView == null) {
                        layout = (LinearLayout) LayoutInflater.from(getContext()).inflate(R.layout.nurse_home_menu_item_bed, parent, false);
                        viewHolder = new ViewHolder(layout.findViewById(R.id.item_bed_oldbed), layout.findViewById(R.id.item_bed_newbed),
                                layout.findViewById(R.id.item_bed_oldbed_edit), layout.findViewById(R.id.item_bed_newbed_edit)
                                , layout.findViewById(R.id.item_bed_pigeon));
                        layout.setTag(viewHolder);
                    } else {
                        layout = (LinearLayout) convertView;
                        viewHolder = (ViewHolder) convertView.getTag();
                    }

                    TextView oldBed = viewHolder.oldBed;
                    oldBed.setVisibility(View.VISIBLE);
                    oldBed.setText("");
                    TextView newBed = viewHolder.newBed;
                    newBed.setVisibility(View.VISIBLE);
                    newBed.setText("");
                    DropEditText oldBedEdt = viewHolder.oldBedEdt;
                    oldBedEdt.removeTextChangedListener(changeOld);
                    oldBedEdt.removeTextChangedListener(chengeNew);
                    oldBedEdt.setText("");
                    oldBedEdt.setVisibility(View.GONE);
                    DropEditText newBedEdt = viewHolder.newBedEdt;
                    newBedEdt.removeTextChangedListener(changeOld);
                    newBedEdt.removeTextChangedListener(chengeNew);
                    newBedEdt.setText("");
                    newBedEdt.setVisibility(View.GONE);
                    IconTextView bedPigeon = viewHolder.bedPigeon;
                    bedPigeon.setVisibility(View.INVISIBLE);
                    bedPigeon.setTextColor(getResources().getColor(R.color.libui_text003, null));
                    bedPigeon.setOnClickListener(null);
                    if (optBed[0] == 0) {//
                        P_Bed p_old = mBed.get(position).oldBed;
                        P_Bed n_new = mBed.get(position).newBed;
                        if (p_old != null)
                            oldBed.setText(p_old.getBedNo());
                        if (n_new != null)
                            newBed.setText(n_new.getBedNo());
                        return layout;
                    }

                    if (optBed[0] == 1) {//add
                        if (mBed.size() == position) {
                            oldBed.setVisibility(View.GONE);
                            newBed.setVisibility(View.GONE);
                            oldBedEdt.setVisibility(View.VISIBLE);
                            newBedEdt.setVisibility(View.VISIBLE);
                            bedPigeon.setVisibility(View.VISIBLE);
                            edittext(oldBedEdt);
                            edittext(newBedEdt);
                            if (OldChengeBed != null)
                                oldBedEdt.setText(OldChengeBed);
                            if (NewChengeBed != null)
                                newBedEdt.setText(NewChengeBed);
                            oldBedEdt.addTextChangedListener(changeOld);
                            newBedEdt.addTextChangedListener(chengeNew);
                            bedPigeon.setTextColor(getResources().getColor(R.color.libui_LawnGreen, null));
                            bedPigeon.setOnClickListener(view -> {
                                String oldbed = oldBedEdt.getText().toString();
                                String newbed = newBedEdt.getText().toString();
                                if (StringUtils.isNotBlank(oldbed) && StringUtils.isNotBlank(newbed)
                                        && !oldbed.equals(newbed)) {
                                    nurseItemViewModel.addBed(oldbed, newbed, new Callback() {
                                        @Override
                                        public void onSuccess(Object o) {
                                            ToastUtils.showShort(R.string.nurse_exbed_suc);
                                            HttpRestCloudService.findTransBedRecordByToDay(new RCRequest(Plat.OFFICEID), null);
                                            OldChengeBed = "";
                                            NewChengeBed = "";
                                        }

                                        @Override
                                        public void onFailure(Throwable t) {
                                            ToastUtils.showShort(R.string.nurse_exbed_fail);
                                        }
                                    });
                                }
//                                nurseItemViewModel
                            });
                        } else {
                            P_Bed p_old = mBed.get(position).oldBed;
                            P_Bed n_new = mBed.get(position).newBed;
                            if (p_old != null)
                                oldBed.setText(p_old.getBedNo());
                            if (n_new != null)
                                newBed.setText(n_new.getBedNo());
                        }
                        return layout;
                    }
                    if (optBed[0] == 2) {//xiugai
                        P_Bed p_old = mBed.get(position).oldBed;
                        P_Bed n_new = mBed.get(position).newBed;
                        if (p_old != null)
                            oldBed.setText(p_old.getBedNo());
                        if (n_new != null)
                            newBed.setText(n_new.getBedNo());
                        bedPigeon.setVisibility(View.VISIBLE);
//                        bedPigeon.setTextColor(getResources().getColor(R.color.libui_LawnGreen, null));
                        if (TranID != null && TranID.bedExchange.getTranID().equals(mBed.get(position).bedExchange.getTranID())) {
                            bedPigeon.setTextColor(getResources().getColor(R.color.libui_LawnGreen, null));
                            oldBed.setVisibility(View.GONE);
                            newBed.setVisibility(View.GONE);
                            oldBedEdt.setVisibility(View.VISIBLE);
                            oldBedEdt.setText(oldBed.getText());
                            newBedEdt.setVisibility(View.VISIBLE);
                            newBedEdt.setText(newBed.getText());
                            edittext(oldBedEdt);
                            edittext(newBedEdt);
                            bedPigeon.setOnClickListener(view -> {
                                String oldbed = oldBedEdt.getText().toString();
                                String newbed = newBedEdt.getText().toString();
                                if (StringUtils.isNotBlank(oldbed) && StringUtils.isNotBlank(newbed)
                                        && !oldbed.equals(newbed)) {
                                    nurseItemViewModel.addBed(TranID.bedExchange, oldbed, newbed, new Callback() {
                                        @Override
                                        public void onSuccess(Object o) {
                                            ToastUtils.showShort(R.string.nurse_exbed_suc);
                                            HttpRestCloudService.findTransBedRecordByToDay(new RCRequest(Plat.OFFICEID), null);
                                        }

                                        @Override
                                        public void onFailure(Throwable t) {
                                            ToastUtils.showShort(R.string.nurse_exbed_fail);
                                        }
                                    });
                                }
                            });
                        } else {
                            bedPigeon.setTextColor(getResources().getColor(R.color.libui_text003, null));
                            oldBed.setVisibility(View.VISIBLE);
                            String str1 = oldBedEdt.getText().toString();
                            if (StringUtils.isBlank(str1))
                                str1 = (String) oldBed.getText();
                            oldBed.setText(str1);
                            newBed.setVisibility(View.VISIBLE);
                            str1 = newBedEdt.getText().toString();
                            if (StringUtils.isBlank(str1))
                                str1 = (String) newBed.getText();
                            newBed.setText(str1);
                            oldBedEdt.setVisibility(View.GONE);
                            newBedEdt.setVisibility(View.GONE);
                        }
                        return layout;
                    }

                    if (optBed[0] == 3) {//shanchu
                        P_Bed p_old = mBed.get(position).oldBed;
                        P_Bed n_new = mBed.get(position).newBed;
                        if (p_old != null)
                            oldBed.setText(p_old.getBedNo());
                        if (n_new != null)
                            newBed.setText(n_new.getBedNo());
                        bedPigeon.setVisibility(View.VISIBLE);
//                        bedPigeon.setTextColor(getResources().getColor(R.color.libui_LawnGreen, null));
                        bedPigeon.setOnClickListener(view -> {
                            nurseItemViewModel.delBed(mBed.get(position).bedExchange.getTranID(), new Callback() {
                                @Override
                                public void onSuccess(Object o) {
                                    ToastUtils.showShort(R.string.nurse_exbed_delsuc);
                                    HttpRestCloudService.findTransBedRecordByToDay(new RCRequest(Plat.OFFICEID), null);
                                }

                                @Override
                                public void onFailure(Throwable t) {
                                    ToastUtils.showShort(R.string.nurse_exbed_delfail);
                                }
                            });
                        });
                        return layout;
                    }
                    return layout;
                }

            };

            nurseMenuCustomLinear.setEditView(bedBaseAdapter, mBed, optBed);
            ((View) bedList.getParent()).setPadding(0, 0, 0, 0);
            bedList.setDivider(getResources().getDrawable(R.drawable.nurse_listview_divider, null));
            bedList.setDividerHeight(DisplayUtils.dip2px(getActivity(), 1));
            bedList.setAdapter(bedBaseAdapter);
        } else {
            bedBaseAdapter.notifyDataSetChanged();
        }
    }


    /**
     * 便签
     */
    private List<P_Note> mNote = new ArrayList<>();
    private short[] optNote = new short[]{0};
    ListView noteList;
    private BaseAdapter noteBaseAdapter;
    P_Note editNote;
    String editTexting;
    String addTexting;
    private TextWatcher noteTextWather = new TextWatcher() {
        @Override
        public void beforeTextChanged(CharSequence s, int start, int count, int after) {

        }

        @Override
        public void onTextChanged(CharSequence s, int start, int before, int count) {
            if (s != null)
                editTexting = s.toString();
            else
                editTexting = "";
        }

        @Override
        public void afterTextChanged(Editable s) {

        }
    };
    private TextWatcher noteTextWatherAdd = new TextWatcher() {
        @Override
        public void beforeTextChanged(CharSequence s, int start, int count, int after) {

        }

        @Override
        public void onTextChanged(CharSequence s, int start, int before, int count) {
            if (s != null)
                addTexting = s.toString();
            else
                addTexting = "";
        }

        @Override
        public void afterTextChanged(Editable s) {

        }
    };

    private void updateNote() {
        NurseMenuCustomLinear nurseMenuCustomLinear = mRootView.findViewById(R.id.fragment_home_note);
        noteList = nurseMenuCustomLinear.findViewById(R.id.menu_content_listview);
        if (noteBaseAdapter == null || noteList.getAdapter() == null) {
            noteList.setOnItemClickListener((parent, view, position, id) -> {
                if (optNote[0] == 2) {
                    editNote = (P_Note) mNote.get(position);
                    editTexting = editNote.getMemoContent();
                    noteBaseAdapter.notifyDataSetChanged();
                }
            });
            noteBaseAdapter = new BaseAdapter() {
                @Override
                public int getCount() {
                    if (optNote[0] == 1)
                        return mNote.size() + 1;
                    return mNote.size();
                }

                @Override
                public Object getItem(int position) {
                    return mNote.get(position);
                }

                @Override
                public long getItemId(int position) {
                    return position;
                }

                class ViewHolder {
                    IconTextView iconText;
                    TextView textView;
                    EditText editText;

                    ViewHolder(IconTextView iconText, TextView textView, EditText editText) {
                        this.iconText = iconText;
                        this.textView = textView;
                        this.editText = editText;
                    }
                }

                @Override
                public View getView(int position, View convertView, ViewGroup parent) {
                    ViewHolder viewHolder;
                    LinearLayout layout;
                    if (convertView == null) {
                        layout = (LinearLayout) LayoutInflater.from(getContext()).inflate(R.layout.nurse_home_menu_item_note, parent, false);
                        viewHolder = new ViewHolder(layout.findViewById(R.id.item_note_star),
                                layout.findViewById(R.id.item_bed_newnote), layout.findViewById(R.id.item_bed_newnote_edit));
                        layout.setTag(viewHolder);
                    } else {
                        layout = (LinearLayout) convertView;
                        viewHolder = (ViewHolder) convertView.getTag();
                    }

                    IconTextView iconText = viewHolder.iconText;
                    TextView textView = viewHolder.textView;
                    textView.setText("");
                    EditText editText = viewHolder.editText;
                    editText.removeTextChangedListener(noteTextWather);
                    editText.removeTextChangedListener(noteTextWatherAdd);
                    editText.setText("");
                    if (!textView.hasOnClickListeners())
                        textView.setOnClickListener(v -> {
                            int ellipsisCount = ((TextView) v).getLayout().getEllipsisCount(textView.getLineCount() - 1);
                            if (ellipsisCount > 0) {
                                HelperView_UI.showContent(getContext(), v, ((TextView) v).getText().toString());
                            }
                        });
                    if (optNote[0] == 0) {
                        textView.setVisibility(View.VISIBLE);
                        textView.setText(mNote.get(position).getMemoContent());
                        editText.setVisibility(View.GONE);
                        iconText.setText(getResources().getString(R.string.libui_star));
                        iconText.setTextColor(getResources().getColor(R.color.libui_109, null));
                        iconText.setOnClickListener(null);
                        return layout;
                    }

                    if (optNote[0] == 1) {
                        if (position != mNote.size()) {
                            textView.setVisibility(View.VISIBLE);
                            textView.setText(mNote.get(position).getMemoContent());
                            editText.setVisibility(View.GONE);
                            iconText.setText(getResources().getString(R.string.libui_star));
                            iconText.setTextColor(getResources().getColor(R.color.libui_109, null));
                            iconText.setOnClickListener(null);
                        } else {
                            textView.setVisibility(View.GONE);
                            textView.setText("");
                            editText.setVisibility(View.VISIBLE);
                            editText.setText("");
                            if (addTexting != null)
                                editText.setText(addTexting);
                            editText.addTextChangedListener(noteTextWatherAdd);
                            iconText.setText(getResources().getString(R.string.libui_pigeon));
                            iconText.setTextColor(getResources().getColor(R.color.libui_LawnGreen, null));
                            iconText.setOnClickListener(view -> {
                                if (StringUtils.isNotBlank(editText.getText().toString()))
                                    nurseItemViewModel.addNote(editText.getText().toString(), new Callback() {
                                        @Override
                                        public void onSuccess(Object o) {
                                            ToastUtils.showShort(R.string.nurse_note_suc);
                                            HttpRestCloudService.findMemorandumByTime(new RCRequest.NoteRequest(Plat.OFFICEID, TimeUtils.getNowFormatTime(TimeUtils.SDF_DATE)),
                                                    null);
                                            addTexting = "";
                                        }

                                        @Override
                                        public void onFailure(Throwable t) {
                                            ToastUtils.showShort(R.string.nurse_note_fail);
                                        }
                                    });
                            });
                        }
                        return layout;
                    }

                    if (optNote[0] == 2) {
                        P_Note note = mNote.get(position);
                        if (editNote != null && note.getMemoID().equals(editNote.getMemoID())) {
                            iconText.setText(getResources().getString(R.string.libui_pigeon));
                            iconText.setTextColor(getResources().getColor(R.color.libui_109, null));
                            if (editTexting != null) {
                                editText.setText(editTexting);
                            }
                            editText.addTextChangedListener(noteTextWather);
                            textView.setVisibility(View.GONE);
                            textView.setText("");
                            textView.setOnClickListener(null);
                            textView.setClickable(false);
                            editText.setVisibility(View.VISIBLE);
                            iconText.setOnClickListener(view -> {
                                note.setMemoContent(editText.getText().toString());
                                nurseItemViewModel.updateNote(note, new Callback() {
                                    @Override
                                    public void onSuccess(Object o) {
                                        ToastUtils.showShort(R.string.nurse_note_updatesuc);
                                        HttpRestCloudService.findMemorandumByTime(new RCRequest.NoteRequest(Plat.OFFICEID, TimeUtils.getNowFormatTime(TimeUtils.SDF_DATE)),
                                                null);
                                        editNote = null;
                                        textView.setVisibility(View.VISIBLE);
                                        editText.setVisibility(View.GONE);
                                        iconText.setText(getResources().getString(R.string.libui_edit));
                                        iconText.setTextColor(getResources().getColor(R.color.libui_text003, null));
                                        textView.setText(mNote.get(position).getMemoContent());
                                    }

                                    @Override
                                    public void onFailure(Throwable t) {
                                        ToastUtils.showShort(R.string.nurse_note_updatefail);
                                    }
                                });
                            });
                        } else {
                            iconText.setText(getResources().getString(R.string.libui_edit));
                            iconText.setTextColor(getResources().getColor(R.color.libui_text003, null));
                            iconText.setOnClickListener(null);
                            textView.setVisibility(View.VISIBLE);
                            textView.setText(mNote.get(position).getMemoContent());
                            textView.setOnClickListener(null);
                            textView.setClickable(false);
                            editText.setVisibility(View.GONE);
                        }
                    }
                    if (optNote[0] == 3) {
                        iconText.setText(getResources().getString(R.string.libui_del));
                        iconText.setTextColor(getResources().getColor(R.color.libui_109, null));
                        textView.setVisibility(View.VISIBLE);
                        editText.setVisibility(View.GONE);
                        textView.setText(mNote.get(position).getMemoContent());
                        iconText.setOnClickListener(v -> {
                            nurseItemViewModel.delNote(mNote.get(position).getMemoID(), new Callback() {
                                @Override
                                public void onSuccess(Object o) {
                                    ToastUtils.showShort(R.string.nurse_note_delsuc);
                                    HttpRestCloudService.findMemorandumByTime(new RCRequest.NoteRequest(Plat.OFFICEID, TimeUtils.getNowFormatTime(TimeUtils.SDF_DATE)),
                                            null);
                                }

                                @Override
                                public void onFailure(Throwable t) {
                                    ToastUtils.showShort(R.string.nurse_note_delfail);
                                }
                            });
                        });
                    }

                    return layout;
                }
            };
            nurseMenuCustomLinear.setEditView(noteBaseAdapter, null, optNote);
            noteList.setAdapter(noteBaseAdapter);
        } else {
            noteBaseAdapter.notifyDataSetChanged();
        }
    }


    /**
     * 借出物
     */
    private List<P_Receipt> mReceipt = new ArrayList<>();
    private short[] optReceipt = new short[]{0};
    ListView receiptList;
    private BaseAdapter receiptBaseAdapter;
    String editBorBedTexting;
    String editBorrowTexting;
    private TextWatcher editBorBedTextWather = new TextWatcher() {
        @Override
        public void beforeTextChanged(CharSequence s, int start, int count, int after) {

        }

        @Override
        public void onTextChanged(CharSequence s, int start, int before, int count) {
            if (s != null)
                editBorBedTexting = s.toString();
            else
                editBorBedTexting = "";
        }

        @Override
        public void afterTextChanged(Editable s) {

        }
    };
    private TextWatcher editBorrowTextWatherAdd = new TextWatcher() {
        @Override
        public void beforeTextChanged(CharSequence s, int start, int count, int after) {

        }

        @Override
        public void onTextChanged(CharSequence s, int start, int before, int count) {
            if (s != null)
                editBorrowTexting = s.toString();
            else
                editBorrowTexting = "";
        }

        @Override
        public void afterTextChanged(Editable s) {

        }
    };

    private void updateReceipt() {
        NurseMenuCustomLinear nurseMenuCustomLinear = mRootView.findViewById(R.id.fragment_home_borrow);
        receiptList = nurseMenuCustomLinear.findViewById(R.id.menu_content_listview);
        if (receiptBaseAdapter == null || receiptList.getAdapter() == null) {
            receiptList.setOnItemClickListener((parent, view, position, id) -> {

            });
            receiptBaseAdapter = new BaseAdapter() {
                @Override
                public int getCount() {
                    if (optReceipt[0] == 1)
                        return mReceipt.size() + 1;
                    return mReceipt.size();
                }

                @Override
                public Object getItem(int position) {
                    return mReceipt.get(position);
                }

                @Override
                public long getItemId(int position) {
                    return position;
                }

                @Override
                public View getView(int position, View convertView, ViewGroup parent) {
                    ViewHolder viewHolder;
                    LinearLayout layout;
                    if (convertView == null) {
                        layout = (LinearLayout) LayoutInflater.from(getContext())
                                .inflate(R.layout.nurse_home_menu_item_receipt, parent, false);
                        viewHolder = new ViewHolder(layout.findViewById(R.id.item_receipt), layout.findViewById(R.id.item_receipt_bed),
                                layout.findViewById(R.id.item_receipt_borrow), layout.findViewById(R.id.item_receipt_bed_edit)
                                , layout.findViewById(R.id.item_receipt_borrow_edit));
                        layout.setTag(viewHolder);
                    } else {
                        layout = (LinearLayout) convertView;
                        viewHolder = (ViewHolder) convertView.getTag();
                    }
                    viewHolder.bedEdit.removeTextChangedListener(editBorBedTextWather);
                    viewHolder.borrowEdit.removeTextChangedListener(editBorrowTextWatherAdd);
                    viewHolder.bedText.setVisibility(View.VISIBLE);
                    viewHolder.bedText.setText("");
                    viewHolder.bedEdit.setVisibility(View.GONE);
                    viewHolder.bedEdit.setText("");
                    viewHolder.borrowText.setVisibility(View.VISIBLE);
                    viewHolder.borrowText.setText("");
                    viewHolder.borrowEdit.setVisibility(View.GONE);
                    viewHolder.borrowEdit.setText("");
                    viewHolder.iconText.setTextColor(getResources().getColor(R.color.libui_text003, null));
                    viewHolder.iconText.setOnClickListener(null);
                    viewHolder.iconText.setTextSize(getResources().getDimension(R.dimen.dimen_for_sp_5_px));
                    if (optReceipt[0] == 0) {
                        P_Receipt receipt = mReceipt.get(position);
                        viewHolder.bedText.setText(receipt.getBedID());
                        viewHolder.borrowText.setText(receipt.getLendName());
                        Date time = receipt.getCreateTime();
                        if (time != null) {
                            String mmdd = TimeUtils.SDF_MMDD.format(time);
                            String hhmm = TimeUtils.SDF_HOUR_MINITES.format(time);
                            viewHolder.iconText.setText(hhmm + "\n" + mmdd);
                        }
                        return layout;
                    }

                    if (optReceipt[0] == 1) {
                        if (position != mReceipt.size()) {
                            P_Receipt receipt = mReceipt.get(position);
                            viewHolder.bedText.setText(receipt.getBedID());
                            viewHolder.borrowText.setText(receipt.getLendName());
                            Date time = receipt.getCreateTime();
                            if (time != null) {
                                String mmdd = TimeUtils.SDF_MMDD.format(time);
                                String hhmm = TimeUtils.SDF_HOUR_MINITES.format(time);
                                viewHolder.iconText.setText(mmdd + "\n" + hhmm);
                            }
                        } else {
                            viewHolder.bedText.setVisibility(View.GONE);
                            viewHolder.bedEdit.setVisibility(View.VISIBLE);
                            viewHolder.borrowText.setVisibility(View.GONE);
                            viewHolder.borrowEdit.setVisibility(View.VISIBLE);
                            if (editBorBedTexting != null)
                                viewHolder.bedEdit.setText(editBorBedTexting);
                            if (editBorrowTexting != null)
                                viewHolder.borrowEdit.setText(editBorrowTexting);
                            edittext(viewHolder.bedEdit);
                            viewHolder.bedEdit.addTextChangedListener(editBorBedTextWather);
                            viewHolder.borrowEdit.addTextChangedListener(editBorrowTextWatherAdd);
                            viewHolder.iconText.setText(getResources().getString(R.string.libui_pigeon));
                            viewHolder.iconText.setTextColor(getResources().getColor(R.color.libui_LawnGreen, null));
                            viewHolder.iconText.setTextSize(getResources().getDimension(R.dimen.dimen_for_sp_8_px));
                            viewHolder.iconText.setOnClickListener(v -> {
                                String bed = viewHolder.bedEdit.getText().toString();
                                String borrow = viewHolder.borrowEdit.getText().toString();
                                if (StringUtils.isNotBlank(bed) && StringUtils.isNotBlank(borrow)) {
                                    nurseItemViewModel.addReceipt(bed, borrow, new Callback() {
                                        @Override
                                        public void onSuccess(Object o) {
                                            editBorBedTexting = "";
                                            editBorrowTexting = "";
                                            ToastUtils.showShort(R.string.nurse_borrow_addsuc);
                                            HttpRestCloudService.FindReceiptRecord(new RCRequest(Plat.OFFICEID),
                                                    null);
                                        }

                                        @Override
                                        public void onFailure(Throwable t) {
                                            ToastUtils.showShort(R.string.nurse_borrow_addfail);
                                        }
                                    });
                                }
                            });
                        }
                        return layout;
                    }

                    if (optReceipt[0] == 3) {
                        P_Receipt receipt = mReceipt.get(position);
                        viewHolder.bedText.setText(receipt.getBedID());
                        viewHolder.borrowText.setText(receipt.getLendName());
                        viewHolder.iconText.setText(getResources().getString(R.string.libui_del));
                        viewHolder.iconText.setTextColor(getResources().getColor(R.color.libui_109, null));
                        viewHolder.iconText.setTextSize(getResources().getDimension(R.dimen.dimen_for_sp_8_px));
                        viewHolder.iconText.setOnClickListener(v -> {
                            String receiptId = receipt.getReceiptID();
                            if (StringUtils.isNotBlank(receiptId)) {
                                nurseItemViewModel.delReceipt(receiptId, new Callback() {
                                    @Override
                                    public void onSuccess(Object o) {
                                        ToastUtils.showShort(R.string.nurse_borrow_backsuc);
                                        HttpRestCloudService.FindReceiptRecord(new RCRequest(Plat.OFFICEID),
                                                null);
                                    }

                                    @Override
                                    public void onFailure(Throwable t) {
                                        ToastUtils.showShort(R.string.nurse_borrow_backfail);
                                    }
                                });
                            }
                        });
                        return layout;
                    }
                    return layout;
                }

                class ViewHolder {
                    IconTextView iconText;
                    TextView bedText, borrowText;
                    DropEditText bedEdit;
                    EditText borrowEdit;

                    public ViewHolder(IconTextView iconText, TextView bedText, TextView borrowText,
                                      DropEditText bedEdit, EditText borrowEdit) {
                        this.iconText = iconText;
                        this.bedText = bedText;
                        this.borrowText = borrowText;
                        this.bedEdit = bedEdit;
                        this.borrowEdit = borrowEdit;
                    }
                }


            };
            nurseMenuCustomLinear.setEditView(receiptBaseAdapter, mReceipt, optReceipt);
            ((View) receiptList.getParent()).setPadding(0, 0, 0, 0);
            receiptList.setDivider(getResources().getDrawable(R.drawable.nurse_listview_divider, null));
            receiptList.setDividerHeight(DisplayUtils.dip2px(getActivity(), 1));
            receiptList.setAdapter(receiptBaseAdapter);
        } else {
            receiptBaseAdapter.notifyDataSetChanged();
        }
    }


    /**
     * 电话簿
     ***/
    private List<P_TelPhone> mTelPhone = new ArrayList<>();
    private BaseAdapter telBaseAdapter;

    private void updateTelAdapter() {
        NurseMenuCustomLinear nurseMenuCustomLinear = mRootView.findViewById(R.id.fragment_home_telbook);
        ListView listView = nurseMenuCustomLinear.findViewById(R.id.menu_content_listview);
        if (telBaseAdapter == null || listView.getAdapter() == null) {
            telBaseAdapter = new BaseAdapter() {
                @Override
                public int getCount() {
                    return mTelPhone.size();
                }

                @Override
                public Object getItem(int position) {
                    return mTelPhone.get(position);
                }

                @Override
                public long getItemId(int position) {
                    return position;
                }

                @Override
                public View getView(int position, View convertView, ViewGroup parent) {
                    ViewHolder viewHolder;
                    if (convertView == null) {
                        convertView = LayoutInflater.from(getContext()).inflate(R.layout.nurse_home_menu_item_tel, parent, false);
                        viewHolder = new ViewHolder(convertView.findViewById(R.id.item_tel_name),
                                convertView.findViewById(R.id.item_tel_phone));
                        convertView.setTag(viewHolder);
                    } else {
                        viewHolder = (ViewHolder) convertView.getTag();
                    }
                    viewHolder.telname.setText(mTelPhone.get(position).getUserName());
                    String tel1 = mTelPhone.get(position).getTelephone();
                    String tel2 = mTelPhone.get(position).getOtherTelephone();
                    viewHolder.telphone.setText(StringUtils.isNotBlank(tel2) ? tel1 + "\n" + tel2 : tel1);
                    return convertView;
                }

                class ViewHolder {
                    TextView telname, telphone;

                    public ViewHolder(TextView name, TextView phone) {
                        telname = name;
                        telphone = phone;
                    }
                }
            };
            listView.setDivider(getResources().getDrawable(R.drawable.nurse_listview_divider, null));
            listView.setDividerHeight(DisplayUtils.dip2px(getActivity(), 1));
            listView.setAdapter(telBaseAdapter);
        } else
            telBaseAdapter.notifyDataSetChanged();

    }

    /**
     * viewpager 初始化第一项数据区域（重要数据区域）
     */
    @NonNull
    TreeMap<P_NurseItem, TreeSet<NurseItem.NurseItemInterface>> important = Maps.newTreeMap();
    //    private List<NurseItem123> mNurseItem123s = new ArrayList<>();
    PagerAdapter mPagerAdapter;
    List<NurseMainDataView> mNurseMainDataView = new ArrayList<>();

    private void updateFirstData() {
        MenuTabLayout menuTabLayout = mRootView.findViewById(R.id.fragment_home_menutab);
        if (mPagerAdapter == null || menuTabLayout.viewPager.getAdapter() == null) {
            for (int i = 0; i < important.size(); i++) {
                mNurseMainDataView.add(new NurseMainDataView(getActivity()));
            }
            mPagerAdapter = new ViewPageAdapter();
            menuTabLayout.viewPager.setAdapter(mPagerAdapter);
            menuTabLayout.tablayout.setupWithViewPager(menuTabLayout.viewPager);
        } else {
            int rest = mNurseMainDataView.size() - important.size();
            if (rest > 0) {
                for (int i = 0; i < Math.abs(rest); i++) {
                    mNurseMainDataView.remove(mNurseMainDataView.size() - 1);
                }
            } else if (rest < 0) {
                for (int i = 0; i < Math.abs(rest); i++) {
                    mNurseMainDataView.add(new NurseMainDataView(getActivity()));
                }
            }
            mPagerAdapter.notifyDataSetChanged();
        }

    }

    class ViewPageAdapter extends PagerAdapter {

        @Override
        public void destroyItem(@NonNull ViewGroup view, int position, @NonNull Object object) {
            view.removeView(mNurseMainDataView.get(position));
        }

        // 当要显示的图片可以进行缓存的时候，会调用这个方法进行显示图片的初始化，我们将要显示的ImageView加入到ViewGroup中，然后作为返回值返回即可
        @NonNull
        @Override
        public Object instantiateItem(@NonNull ViewGroup view, int position) {
            mNurseMainDataView.get(position).setDataShow(getTreeMap(position, important), nurseItemViewModel);
            view.addView(mNurseMainDataView.get(position));
            return mNurseMainDataView.get(position);
        }

        @Override
        public int getCount() {
            return mNurseMainDataView.size();
        }

        @Override
        public boolean isViewFromObject(@NonNull View view, @NonNull Object o) {
            return view == o;
        }

        @Override
        public CharSequence getPageTitle(int position) {
            int pos = 0;
            for (P_NurseItem key : important.keySet()) {
                if (pos == position) {
                    return key.getItemName();
                }

                pos++;
            }
            return "标题无";
        }
    }


    /**
     * RecycleView
     */
    @NonNull
//    private List<NurseSubItem> secNurseItems = new ArrayList<>();
    private LinkedList<NurseItem.UmImportantContent> umImportantContents = Lists.newLinkedList();
    NurseItemAdapter nurseItemAdapter;

    private void updateRecycle() {
        if (nurseItemAdapter == null || fragment_home_recyc.getAdapter() == null) {
            GridLayoutManager gridLayoutManager = new GridLayoutManager(getActivity(), 6);
            gridLayoutManager.setSpanSizeLookup(new GridLayoutManager.SpanSizeLookup() {
                @Override
                public int getSpanSize(int pos) {
                    NurseItem.UmImportantContent umImportantContent = umImportantContents.get(pos);
                    if (umImportantContent.isMultiple)
                        return umImportantContent.maxColmSpan;
                    else
                        return 1;
                }
            });
            fragment_home_recyc.setLayoutManager(gridLayoutManager);
            nurseItemAdapter = new NurseItemAdapter();
            fragment_home_recyc.setAdapter(nurseItemAdapter);
            fragment_home_recyc.addItemDecoration(new RecyclerView.ItemDecoration() {
                @Override
                public void getItemOffsets(@NonNull Rect outRect, @NonNull View view, @NonNull RecyclerView parent, @NonNull RecyclerView.State state) {
                    super.getItemOffsets(outRect, view, parent, state);
                    outRect.bottom = DisplayUtils.dip2px(NursePage.this.getActivity(), 6);
                    int index = parent.getChildAdapterPosition(view);
                    outRect.left = DisplayUtils.dip2px(NursePage.this.getActivity(), 3);
                    outRect.right = DisplayUtils.dip2px(NursePage.this.getActivity(), 3);
//                    if (index % 6 != 0)
//                        outRect.left = DisplayUtils.dip2px(NursePage.this.getActivity(), 3);
//                    if (index % 6 != 5)
//                        outRect.right = DisplayUtils.dip2px(NursePage.this.getActivity(), 3);
                }
            });
        } else {
            nurseItemAdapter.notifyDataSetChanged();
        }
    }

    class NurseItemAdapter extends RecyclerView.Adapter {

        class ViewHolder extends RecyclerView.ViewHolder {

            public ViewHolder(@NonNull View itemView) {
                super(itemView);
            }
        }

        @Override
        public int getItemViewType(int position) {
            NurseItem.UmImportantContent umImportantContent = umImportantContents.get(position);
            if (!umImportantContent.isMultiple) {
                return 0;
            } else {
                return 1;
            }
        }

        @NonNull
        @Override
        public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup viewGroup, int i) {
            if (i == 0) {
                View view = NursePage.this.mInflater.inflate(R.layout.nurse_menu_item, viewGroup, false);
                GridLayout frameLayout = view.findViewById(R.id.menu_item_content);
                frameLayout.setOutlineProvider(new ViewOutlineProvider() {
                    @Override
                    public void getOutline(View view, Outline outline) {
                        int px = DisplayUtils.dip2px(getContext(), 4);
                        outline.setRoundRect(px, px, view.getWidth() - px, view.getHeight() - 12, 5);
                    }
                });
                return new ViewHolder(view);
            } else {
                return new ViewHolder(new NurseUnMainRecycleView(getContext(), nurseItemViewModel));
            }
        }

        @Override
        public void onBindViewHolder(@NonNull RecyclerView.ViewHolder viewHolder, int i) {
            NurseItem.UmImportantContent umImportantContent = umImportantContents.get(i);
            if (!umImportantContent.isMultiple) {
                short lines = 7;
                LinearLayout layout = (LinearLayout) viewHolder.itemView;
                TextView textView = layout.findViewById(R.id.menu_title_text);
                try {
                    textView.setText(umImportantContent.unimportant_data.get(0).getName());
                    textView.setTextColor(umImportantContent.unimportant_data.get(0).getTitleColor());

                } finally {
                }
                NurseItem.NurseItemContent itemContent = umImportantContent.unimportant_data.get(0);
                LinkedList<P_Patient> patients = itemContent.p_patients;
                CircleTextView circle = viewHolder.itemView.findViewById(R.id.maindata_item_total);
                GridLayout grdview = viewHolder.itemView.findViewById(R.id.menu_item_content);
                circle.setBackgroundColor(Color.parseColor("#829DA7"));
                circle.setText(String.valueOf(patients.size()));
                circle.setGravity(Gravity.CENTER);
                circle.setForegroundGravity(Gravity.CENTER);
                if (patients.size() > lines * 2)
                    pendContent(patients.subList(0, lines * 2), itemContent, grdview);
                else
                    pendContent(patients, itemContent, grdview);
                short size = (short) patients.size();

                if (size > 0) {
                    TextView tv1 = layout.findViewById(R.id.maindata_item_circletv);
                    tv1.setVisibility(View.VISIBLE);
                    String sum = String.valueOf((int) Math.ceil((float) size / (lines * 2)));
                    tv1.setText("1/" + sum);
                    tv1.setBackgroundColor(itemContent.getTitleColor());
                    tv1.setTextColor(getContext().getColor(R.color.libui_White));
                    tv1.setVisibility(View.VISIBLE);
                    tv1.setTag(0);
                    tv1.setOnClickListener(v -> {
                        Integer index = (Integer) v.getTag();
                        short next_pos = (short) (index + lines * 2);
                        if (next_pos >= size)
                            next_pos = 0;
                        tv1.setTag((int) next_pos);
                        int cur = next_pos + lines * 2;
                        if (cur <= patients.size()) {
                            pendContent(patients.subList(next_pos, cur), itemContent, grdview);
                        } else {
                            pendContent(patients.subList(next_pos, patients.size()), itemContent, grdview);
                        }
                        int molecule = next_pos / (lines * 2) + 1;
                        tv1.setText(molecule + "/" + sum);
                    });
                } else {
                    TextView tv1 = layout.findViewById(R.id.maindata_item_circletv);
                    tv1.setVisibility(View.GONE);
                }
            } else {
                NurseUnMainRecycleView recycleView = (NurseUnMainRecycleView) viewHolder.itemView;
                recycleView.setDataShow(umImportantContent.unimportant_data);
            }
        }

        private void pendContent(List<P_Patient> patients, NurseItem.NurseItemContent itemContent, GridLayout grdview) {
            grdview.removeAllViews();
            for (P_Patient patient : patients) {
                GridLayout.LayoutParams mLayoutParams = new GridLayout.LayoutParams();
                mLayoutParams.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1, 1.0f);
//                        mLayoutParams.rowSpec = GridLayout.spec(GridLayout.UNDEFINED, 1, 1.0f);
                mLayoutParams.height = dtp(26);
                NurseItemTextView textView1 = new NurseItemTextView(getContext());
                textView1.setLayoutParams(mLayoutParams);
                textView1.setTextSize(12);
                textView1.setPadding(dtp(0), dtp(5), 0, dtp(0));
                textView1.setText(patient.getBedNO());
                ColorStateList states = new ColorStateList(new int[][]{new int[]{android.R.attr.state_pressed},
                        new int[]{-android.R.attr.state_pressed}}, new int[]{Color.BLACK, itemContent.getBedColor()});
                textView1.setTextColor(states);
//                textView1.setRemindData();
                if (!"消息提醒".equals(itemContent.p_nurseItem.getItemType()))
                    textView1.setOnClickListener(textview -> {
                        if (!ButtonUtils.isButtonLock(500) && patient.getUUID() != 0)
                            MainPopueWindow.show(getContext(), textview, patient.getUUID(), itemContent, nurseItemViewModel);
                    });
                grdview.addView(textView1);
            }
        }

        @Override
        public int getItemCount() {
            return umImportantContents.size();
        }
    }


    private TreeSet<NurseItem.NurseItemInterface> getTreeMap(int position, TreeMap<P_NurseItem, TreeSet<NurseItem.NurseItemInterface>> treeMap) {
        int pos = 0;
        for (TreeSet<NurseItem.NurseItemInterface> value : treeMap.values()) {
            if (pos == position)
                return value;
            pos++;
        }
        return null;
    }

    private void edittext(DropEditText edit) {
        List<BedPatient> bedPatients = nurseItemViewModel.getAllBedPatient();
        edit.setAdapter(new BaseAdapter() {
            @Override
            public int getCount() {
                return bedPatients.size();
            }

            @Override
            public Object getItem(int position) {
                return bedPatients.get(position).bed.getBedNo();
            }

            @Override
            public long getItemId(int position) {
                return position;
            }

            @Override
            public View getView(int position, View convertView, ViewGroup parent) {
                TextView textView = (TextView) mInflater.inflate(R.layout.nurse_home_menu_item_bed_edit, parent, false);

                textView.setText(bedPatients.get(position).bed.getBedNo());
                textView.setTextSize(getContext().getResources().getDimension(R.dimen.dimen_for_sp_10_px));
                String str_color = bedPatients.get(position).color;
                if (StringUtils.isNotBlank(str_color))
                    textView.setTextColor(Color.parseColor(str_color));
                else {
                    textView.setText(bedPatients.get(position).bed.getBedNo() + " 空");
                    textView.setTextColor(Color.parseColor("#000000"));
                }
                return textView;
            }
        });
    }

    public int dtp(float dpValue) {
        return DisplayUtils.dip2px(getContext(), dpValue);
    }
}
