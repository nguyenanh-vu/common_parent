package com.nguyenanhvu.serialisation.impl;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.apache.commons.configuration2.INIConfiguration;
import org.json.simple.JSONObject;

import com.nguyenanhvu.serialisation.DataModel;
import com.nguyenanhvu.serialisation.Field;

public abstract class AbstractDataModel<T extends AbstractDataModel<T>> implements DataModel<T> {
	
	protected final Map<String, Field<?,T>> fieldMap;
	protected final Map<String, Field<?,T>> csvFieldMap;
	
	protected AbstractDataModel(Set<Field<?,T>> fields) {
		fieldMap = new HashMap<>();
		csvFieldMap = new HashMap<>();
		for (Field<?,T> f : fields) {
			fieldMap.put(f.getName().trim().toUpperCase(), f);
			registerField(f);
		}
	}
	
	private void registerField(Field<?,T> field) {
		csvFieldMap.put(field.getName().trim().toUpperCase(), field);
		if (field instanceof DataModelField) {
			registerSubField((DataModelField<?,T>) field);
		}
	}
	
	private <U extends DataModel<U>> void registerSubField(DataModelField<U,T> subField) {
		for (Field<?,U> f : subField.getSubFields()) {
			registerField(
					f.withValueGetter(subField.valueGetter)
					.withName(subField.name + '.' + f.getName()) );
		}
	}
	
	@Override
	public Set<Field<?,T>> getFields() {
		return new HashSet<>(fieldMap.values());
	}

	@Override
	public Map<String, Field<?,T>> getFieldAsMap() {
		return Collections.unmodifiableMap(fieldMap);
	}

	@Override
	public Field<?,T> getField(String name) {
		if (name == null || name.isEmpty()) {
			return null;
		}
		return fieldMap.getOrDefault(name.trim().toUpperCase(), null);
	}

	public Field<?,T> getCsvField(String name) {
		if (name == null || name.isEmpty()) {
			return null;
		}
		return csvFieldMap.getOrDefault(name.trim().toUpperCase(), null);
	}

	@SuppressWarnings("unchecked")
	@Override
	public boolean read(Map<String, Object> map) {
		for (Field<?,T> f : fieldMap.values()) {
			if (!f.readToModel(map, (T) this)) {
				return false;
			}
		}
		return true;
	}

	@SuppressWarnings("unchecked")
	@Override
	public boolean readJson(JSONObject o) {
		for (Field<?,T> f : fieldMap.values()) {
			if (!f.readJsonToModel(o, (T) this)) {
				return false;
			}
		}
		return true;
	}

	@Override
	public boolean readIni(INIConfiguration config) {
		return readIni(config, Collections.emptyList());
	}

	@SuppressWarnings("unchecked")
	public boolean readIni(INIConfiguration config, List<String> section) {
		for (Field<?,T> f : fieldMap.values()) {
			if (!f.readIniToModel(config, section, (T) this)) {
				return false;
			}
		}
		return true;
	}

	@SuppressWarnings("unchecked")
	@Override
	public boolean readCsv(Map<String, Integer> headers, String[] values) {
		for (Field<?,T> f : csvFieldMap.values()) {
			if (!f.readCsvToModel(headers, values, (T) this)) {
				return false;
			}
		}
		return true;
	}

	@SuppressWarnings("unchecked")
	@Override
	public void toJson(JSONObject o) {
		for (Field<?,T> f : fieldMap.values()) {
			f.writeJsonFromModel(o, (T) this);
		}
	}

	@SuppressWarnings("unchecked")
	@Override
	public void toMap(Map<String, Object> map) {
		for (Field<?,T> f : fieldMap.values()) {
			f.writeFromModel(map, (T) this);
		}
	}

	@SuppressWarnings("unchecked")
	@Override
	public String toCsv(Set<String> headers, String separator) {
		List<String> buffer = new ArrayList<>();
		for (String s : headers) {
			String res = null;
			Field<?, T> field = getCsvField(s);
			if (field != null) {
				res = field.toStringFromModel((T) this);
			}
			if (res != null) {
				res = "";
			}
			buffer.add(res);
		}
		return String.join(separator, buffer);
	}

}
