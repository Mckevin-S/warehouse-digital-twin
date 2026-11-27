interface Props {
  title?: string;
  errors: string[] | undefined;
}

export function ErrorAlert({ title = 'Impossible de continuer', errors }: Props) {
  if (!errors || errors.length === 0) return null;
  return (
    <div className="alert" role="alert">
      <strong>{title}</strong>
      {errors.length === 1 ? <p>{errors[0]}</p> : (
        <ul>
          {errors.map((e) => (
            <li key={e}>{e}</li>
          ))}
        </ul>
      )}
    </div>
  );
}
