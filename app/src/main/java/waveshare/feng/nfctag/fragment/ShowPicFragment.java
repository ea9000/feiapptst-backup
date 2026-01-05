package waveshare.feng.nfctag.fragment;

import android.app.Fragment;
import android.os.Bundle;

import androidx.annotation.Nullable;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import waveshare.feng.nfctag.R;

public class ShowPicFragment extends Fragment  {


    @Nullable
    @Override
    public View onCreateView(LayoutInflater inflater, @Nullable ViewGroup container, Bundle savedInstanceState) {
        return initView();
    }

    @Override
    public void onActivityCreated(@Nullable Bundle savedInstanceState) {
        super.onActivityCreated(savedInstanceState);

    }

    private View initView(){
        View view=View.inflate(getActivity(), R.layout.show_gallery_fragment, null);

        return view;
    }




}
