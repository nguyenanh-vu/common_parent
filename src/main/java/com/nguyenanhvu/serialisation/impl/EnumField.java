package com.nguyenanhvu.serialisation.impl;

import java.util.function.BiConsumer;
import java.util.function.Function;

import com.nguyenanhvu.serialisation.DataModel;

import lombok.NonNull;

public class EnumField<T extends Enum<T>, U extends DataModel<U>> extends AbstractStringField<T, U> {

	@NonNull
	private final Class<T> clazz;
	
	public EnumField(
			boolean optional,
			@NonNull String name,
			T defaultValue,
			@NonNull Function<U, T> valueGetter,
			@NonNull BiConsumer<U, T> valueSetter,
			@NonNull Class<T> clazz
			) {
		super(optional, name, defaultValue, valueGetter, valueSetter);
		this.clazz = clazz;
	}
	
	@Override
	protected T fromString(String s) {
		try {
			return Enum.valueOf(clazz, s.trim());
		} catch (IllegalArgumentException e) {
			return getDefaultValue();
		}
	}

	@Override
	public String toString(T value) {
		return value.name();
	}

	@Override
	public EnumField<T,U> withName(String name) {
		return new EnumField<T,U>(optional, name, defaultValue, valueGetter, valueSetter, clazz);
	}

	@Override
	public <V extends DataModel<V>> EnumField<T,V> withValueGetter(Function<V, U> valueGetter) {
		return new EnumField<>(
				optional,
				name,
				defaultValue,
				v -> this.valueGetter.apply(valueGetter.apply(v)),
				(v,w) -> this.valueSetter.accept(null, w),
				clazz);
	}

}
