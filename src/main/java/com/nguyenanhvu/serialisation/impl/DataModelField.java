package com.nguyenanhvu.serialisation.impl;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.function.Function;

import org.apache.commons.configuration2.INIConfiguration;
import org.json.simple.JSONObject;

import com.nguyenanhvu.serialisation.DataModel;
import com.nguyenanhvu.serialisation.Factory;
import com.nguyenanhvu.serialisation.Field;

import lombok.NonNull;

public class DataModelField<T extends DataModel<T>, U extends DataModel<U>> extends AbstractField<T,U> {

	@NonNull
	private final Factory<T> factory;
	
	public DataModelField(
			boolean optional,
			@NonNull String name,
			T defaultValue,
			@NonNull Function<U, T> valueGetter,
			@NonNull BiConsumer<U, T> valueSetter,
			@NonNull Factory<T> factory) {
		super(optional, name, defaultValue, valueGetter, valueSetter);
		this.factory = factory;
	}
	
	public Set<Field<?,T>> getSubFields() {
		return factory.getFields(); 
	}

	@Override
	public T read(Map<String, Object> map) {
		Object res = map == null ? null : map.get(name);
		if (!(res instanceof Map)) {
			return getDefaultValue();
		}
		try {
			@SuppressWarnings("unchecked")
			Map<String, Object> data = (Map<String, Object>) res;
			return factory.read(data);
		} catch(Exception e) {
			return getDefaultValue();
		}
	}

	@Override
	public T readJson(JSONObject json) {
		Object res = json == null ? null : json.get(name);
		if (!(res instanceof JSONObject)) {
			return getDefaultValue();
		}
		try {
			JSONObject data = (JSONObject) res;
			return factory.readJson(data);
		} catch(Exception e) {
			return getDefaultValue();
		}
	}

	@Override
	public T readIni(INIConfiguration config, List<String> section) {
		String res = config == null ? null : config.getString(getIniKey(section));
		if (res == null || res.isEmpty()) {
			return getDefaultValue();
		}
		try {
			List<String> subsection = new ArrayList<>();
			subsection.addAll(section);
			subsection.add(res);
			return factory.readIni(config, subsection);
		} catch(Exception e) {
			return getDefaultValue();
		}
	}

	@SuppressWarnings("unchecked")
	@Override
	public void writeJson(JSONObject json, T value) {
		if (json != null) {
			if (value == null) {
				json.put(name, null);
			} else {
				JSONObject j = new JSONObject();
				value.toJson(j);
				json.put(name, j);
			}
		}
	}

	@Override
	public void write(Map<String, Object> map, T value) {
		if (map != null) {
			if (value == null) {
				map.put(name, null);
			} else {
				Map<String, Object> submap = new HashMap<>();
				value.toMap(submap);
				map.put(name, submap);
			}
		}
	}

	@Override
	protected T fromString(String s) {
		return getDefaultValue();
	}

	@Override
	public DataModelField<T,U> withName(String name) {
		return new DataModelField<T,U>(optional, name, defaultValue, valueGetter, valueSetter, factory);
	}

	@Override
	public <V extends DataModel<V>> DataModelField<T,V> withValueGetter(Function<V, U> valueGetter) {
		return new DataModelField<>(
				optional,
				name,
				defaultValue,
				v -> this.valueGetter.apply(valueGetter.apply(v)),
				(v,w) -> this.valueSetter.accept(null, w),
				factory);
	}

}
